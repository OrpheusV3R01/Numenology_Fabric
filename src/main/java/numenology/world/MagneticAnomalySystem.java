package numenology.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import numenology.block.ModBlocks;
import numenology.block.NumenWorldState;
import numenology.energy.AnomalyType;
import numenology.energy.NumenChunkData;
import numenology.energy.NumenEnergyManager;

/**
 * 🧲 Магнитная аномалия: расползание и отступление пятна магнетита.
 *
 * Логика:
 *  - stability < 60  → с шансом 20% за проверку пятно растёт;
 *  - stability > 70  → с шансом 20% за проверку пятно отступает;
 *  - между порогами — гистерезис, ничего не происходит.
 */
public class MagneticAnomalySystem {

    private static final int CHECK_INTERVAL = 200;          // проверка раз в 10 секунд
    private static final double ANOMALY_CHANCE = 0.20;      // шанс успешной проверки
    private static final int SPREAD_STABILITY_BELOW = 60;   // ниже — аномалия появляется
    private static final int RECEDE_STABILITY_ABOVE = 70;   // выше — аномалия исчезает
    private static final int ZONE_RADIUS = 8;               // радиус пятна в блоках
    private static final int MAX_BLOCKS_PER_ROLL = 4;       // блоков за одну успешную проверку

    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter < CHECK_INTERVAL) return;
            tickCounter = 0;

            for (ServerWorld world : server.getWorlds()) {
                NumenWorldState state = NumenWorldState.get(world);
                Random random = world.getRandom();
                boolean changed = false;

                for (var entry : state.getAllChunks().entrySet()) {
                    NumenChunkData data = entry.getValue();

                    // Чанк занят другой аномалией — не трогаем его
                    if (data.getAnomalyType() == AnomalyType.GRAVITON) {
                        continue;
                    }

                    // Отсекаем чанки, которым аномалия сейчас не интересна
                    if (!data.hasMagneticAnomaly()
                            && data.getStability() >= SPREAD_STABILITY_BELOW) {
                        continue;
                    }
                    if (data.hasMagneticAnomaly()
                            && data.getStability() <= RECEDE_STABILITY_ABOVE) {
                        continue;
                    }

                    ChunkPos chunkPos = new ChunkPos(entry.getKey());
                    if (!world.getChunkManager().isChunkLoaded(chunkPos.x, chunkPos.z)) continue;

                    if (data.getStability() < SPREAD_STABILITY_BELOW) {
                        if (random.nextDouble() < ANOMALY_CHANCE) {
                            changed |= spread(world, chunkPos, data, random);
                        }
                    } else if (data.getStability() > RECEDE_STABILITY_ABOVE) {
                        if (random.nextDouble() < ANOMALY_CHANCE) {
                            changed |= recede(world, data, random);
                        }
                    }
                }

                if (changed) {
                    state.markDirty();
                }
            }
        });
    }

    /**
     * Отладочный форс: несколько раз пытается вырастить пятно в указанном чанке,
     * игнорируя порог стабильности. Используется командой /numen anomaly.
     */
    public static void forceAnomaly(ServerWorld world, ChunkPos pos) {
        NumenChunkData data = NumenEnergyManager.getChunk(world, pos);
        Random random = world.getRandom();

        for (int i = 0; i < 6 && !data.hasMagneticAnomaly(); i++) {
            spread(world, pos, data, random);
        }
        // Доращиваем пятно ещё несколько раз, чтобы оно было заметным
        for (int i = 0; i < 5; i++) {
            spread(world, pos, data, random);
        }

        NumenWorldState.get(world).markDirty();
    }

    // ==============================
    // 🌱 РОСТ АНОМАЛИИ
    // ==============================
    private static boolean spread(ServerWorld world, ChunkPos chunkPos, NumenChunkData data, Random random) {
        boolean isNew = data.getAnomalyType() != AnomalyType.MAGNETIC;

        BlockPos center = isNew
                ? pickCenter(world, chunkPos, random)
                : new BlockPos(data.getAnomalyCenterX(), 0, data.getAnomalyCenterZ());

        int centerX = center.getX();
        int centerZ = center.getZ();
        int surfaceY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ);

        int converted = 0;
        // Пробуем больше позиций, чем нужно: часть попадёт в неподходящие блоки
        for (int attempt = 0; attempt < 16 && converted < MAX_BLOCKS_PER_ROLL; attempt++) {
            int offsetX = random.nextInt(ZONE_RADIUS * 2 + 1) - ZONE_RADIUS;
            int offsetZ = random.nextInt(ZONE_RADIUS * 2 + 1) - ZONE_RADIUS;
            if (offsetX * offsetX + offsetZ * offsetZ > ZONE_RADIUS * ZONE_RADIUS) continue;

            // От -8 до +4 блоков от поверхности: пятно видно и на земле, и в пещерах
            int offsetY = random.nextInt(13) - 8;
            BlockPos pos = new BlockPos(centerX + offsetX, surfaceY + offsetY, centerZ + offsetZ);

            if (!isInsideWorld(world, pos)) continue;
            if (!isExposed(world, pos)) continue;

            BlockState state = world.getBlockState(pos);
            Block replacement = getMagnetiteVariant(state);
            if (replacement == null) continue;

            world.setBlockState(pos, replacement.getDefaultState(), Block.NOTIFY_ALL);
            converted++;
        }

        // Если в этой зоне конвертировать нечего (океан, пустыня и т.п.) —
        // аномалию не зажигаем, иначе игроки будут зря сканировать чанк
        if (isNew && converted > 0) {
            data.setAnomalyCenter(centerX, centerZ);
            data.setAnomalyType(AnomalyType.MAGNETIC);
        }

        return converted > 0;
    }

    /**
     * Выбирает центр пятна в колонке, где поверхность выглядит естественно.
     */
    private static BlockPos pickCenter(ServerWorld world, ChunkPos chunkPos, Random random) {
        BlockPos fallback = new BlockPos(
                chunkPos.getStartX() + random.nextInt(16),
                0,
                chunkPos.getStartZ() + random.nextInt(16)
        );

        for (int attempt = 0; attempt < 8; attempt++) {
            int x = chunkPos.getStartX() + random.nextInt(16);
            int z = chunkPos.getStartZ() + random.nextInt(16);
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            BlockPos pos = new BlockPos(x, y, z);

            if (!isInsideWorld(world, pos)) continue;

            BlockState state = world.getBlockState(pos);
            if (state.isOf(Blocks.GRASS_BLOCK)
                    || state.isOf(Blocks.DIRT)
                    || state.isOf(Blocks.COARSE_DIRT)
                    || state.isOf(Blocks.PODZOL)
                    || state.isOf(Blocks.STONE)
                    || state.isOf(Blocks.COBBLESTONE)) {
                return pos;
            }

            fallback = pos;
        }
        return fallback;
    }

    // ==============================
    // 🍂 ОТСТУПЛЕНИЕ АНОМАЛИИ
    // ==============================
    private static boolean recede(ServerWorld world, NumenChunkData data, Random random) {
        int centerX = data.getAnomalyCenterX();
        int centerZ = data.getAnomalyCenterZ();
        int surfaceY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ);

        int reverted = 0;
        boolean magnetiteLeft = false;

        for (int y = surfaceY - 8; y <= surfaceY + 4; y++) {
            for (int dx = -ZONE_RADIUS; dx <= ZONE_RADIUS; dx++) {
                for (int dz = -ZONE_RADIUS; dz <= ZONE_RADIUS; dz++) {
                    if (dx * dx + dz * dz > ZONE_RADIUS * ZONE_RADIUS) continue;
                    BlockPos pos = new BlockPos(centerX + dx, y, centerZ + dz);
                    if (!isInsideWorld(world, pos)) continue;

                    BlockState state = world.getBlockState(pos);
                    if (!state.isOf(ModBlocks.MAGNETITE_SOIL) && !state.isOf(ModBlocks.MAGNETITE_ROCK)) {
                        continue;
                    }

                    if (reverted < MAX_BLOCKS_PER_ROLL) {
                        world.setBlockState(pos, getRevertedVariant(world, pos, state, random), Block.NOTIFY_ALL);
                        reverted++;
                    } else {
                        magnetiteLeft = true;
                    }
                }
            }
        }

        // Магнетита в зоне не осталось — аномалия погасла
        if (!magnetiteLeft) {
            data.setAnomalyType(AnomalyType.NONE);
        }

        return reverted > 0 || !magnetiteLeft;
    }

    // ==============================
    // 🔧 ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ==============================
    private static Block getMagnetiteVariant(BlockState state) {
        if (state.isOf(Blocks.GRASS_BLOCK)
                || state.isOf(Blocks.DIRT)
                || state.isOf(Blocks.COARSE_DIRT)
                || state.isOf(Blocks.PODZOL)) {
            return ModBlocks.MAGNETITE_SOIL;
        }
        if (state.isOf(Blocks.STONE) || state.isOf(Blocks.COBBLESTONE)) {
            return ModBlocks.MAGNETITE_ROCK;
        }
        return null;
    }

    private static BlockState getRevertedVariant(ServerWorld world, BlockPos pos, BlockState state, Random random) {
        if (state.isOf(ModBlocks.MAGNETITE_SOIL)) {
            // Земля под открытым небом снова зарастает травой
            return world.getBlockState(pos.up()).isAir()
                    ? Blocks.GRASS_BLOCK.getDefaultState()
                    : Blocks.DIRT.getDefaultState();
        }
        return random.nextFloat() < 0.25f
                ? Blocks.COBBLESTONE.getDefaultState()
                : Blocks.STONE.getDefaultState();
    }

    private static boolean isExposed(ServerWorld world, BlockPos pos) {
        return world.getBlockState(pos.up()).isAir()
                || world.getBlockState(pos.north()).isAir()
                || world.getBlockState(pos.south()).isAir()
                || world.getBlockState(pos.east()).isAir()
                || world.getBlockState(pos.west()).isAir();
    }

    private static boolean isInsideWorld(ServerWorld world, BlockPos pos) {
        return pos.getY() >= world.getBottomY() && pos.getY() < world.getTopY();
    }
}
