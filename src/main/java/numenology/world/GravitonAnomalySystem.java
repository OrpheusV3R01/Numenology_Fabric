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
 * 🌀 Гравитационная аномалия «Гравитон».
 *
 * Причина появления — истощение энергетического поля чанка:
 *  - energy < 20% от максимума → с шансом 10% пятно гравитина проявляется;
 *  - energy > 25% от максимума → с шансом 90% пятно отступает.
 * Разные пороги на вход и выход дают гистерезис: аномалия не мигает,
 * если энергия колеблется вокруг границы.
 *
 * Пятно ограничено: в зоне не может быть больше MAX_GRAVITIN_BLOCKS блоков
 * гравитина. Лимит проверяется до конвертации, а не после.
 */
public class GravitonAnomalySystem {

    private static final int CHECK_INTERVAL = 200;            // проверка раз в 10 секунд
    private static final double APPEAR_CHANCE = 0.10;         // шанс появления за проверку
    private static final double FADE_CHANCE = 0.90;           // шанс исчезновения за проверку
    private static final double ENERGY_LOW_FRACTION = 0.20;   // ниже — аномалия появляется
    private static final double ENERGY_HIGH_FRACTION = 0.25;  // выше — аномалия исчезает
    private static final int ZONE_RADIUS = 10;                // радиус пятна в блоках
    private static final int ZONE_DOWN = 10;                  // глубина пятна от поверхности
    private static final int ZONE_UP = 5;                     // высота пятна над поверхностью
    private static final int MAX_GRAVITIN_BLOCKS = 14;        // предел блоков гравитина в зоне
    private static final int MAX_BLOCKS_PER_ROLL = 4;         // блоков за один проход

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

                    // Чанк занят магнитной аномалией — не трогаем его
                    if (data.getAnomalyType() == AnomalyType.MAGNETIC) {
                        continue;
                    }

                    if (!data.hasGravitonAnomaly() && !isEnergyLow(data)) {
                        continue;
                    }
                    if (data.hasGravitonAnomaly() && !isEnergyHigh(data)) {
                        continue;
                    }

                    ChunkPos chunkPos = new ChunkPos(entry.getKey());
                    if (!world.getChunkManager().isChunkLoaded(chunkPos.x, chunkPos.z)) continue;

                    if (!data.hasGravitonAnomaly()) {
                        if (random.nextDouble() < APPEAR_CHANCE) {
                            changed |= spread(world, chunkPos, data, random);
                        }
                    } else if (random.nextDouble() < FADE_CHANCE) {
                        changed |= recede(world, data, random);
                    }
                }

                if (changed) {
                    state.markDirty();
                }
            }
        });
    }

    /**
     * Отладочный форс: выращивает пятно в указанном чанке,
     * игнорируя энергию. Используется командой /numen anomaly graviton.
     */
    public static void forceAnomaly(ServerWorld world, ChunkPos pos) {
        NumenChunkData data = NumenEnergyManager.getChunk(world, pos);
        Random random = world.getRandom();

        for (int i = 0; i < 10; i++) {
            spread(world, pos, data, random);
        }

        NumenWorldState.get(world).markDirty();
    }

    private static boolean isEnergyLow(NumenChunkData data) {
        return data.getEnergy() < data.getMaxEnergy() * ENERGY_LOW_FRACTION;
    }

    private static boolean isEnergyHigh(NumenChunkData data) {
        return data.getEnergy() > data.getMaxEnergy() * ENERGY_HIGH_FRACTION;
    }

    // ==============================
    // 🌀 РОСТ АНОМАЛИИ
    // ==============================
    private static boolean spread(ServerWorld world, ChunkPos chunkPos, NumenChunkData data, Random random) {
        boolean isNew = !data.hasGravitonAnomaly();

        BlockPos center = isNew
                ? pickCenter(world, chunkPos, random)
                : new BlockPos(data.getAnomalyCenterX(), 0, data.getAnomalyCenterZ());

        int centerX = center.getX();
        int centerZ = center.getZ();
        int surfaceY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ);

        // Сколько ещё блоков можно поставить до предела
        int remaining = MAX_GRAVITIN_BLOCKS - countGravitin(world, centerX, surfaceY, centerZ);
        if (remaining <= 0) {
            return false;
        }

        int converted = 0;
        int limit = Math.min(remaining, MAX_BLOCKS_PER_ROLL);

        // Попыток больше, чем блоков: часть точек падает в воздух над землёй
        // или в сплошную породу без выхода воздуха, и такие позиции отсеиваются
        for (int attempt = 0; attempt < 24 && converted < limit; attempt++) {
            int offsetX = random.nextInt(ZONE_RADIUS * 2 + 1) - ZONE_RADIUS;
            int offsetZ = random.nextInt(ZONE_RADIUS * 2 + 1) - ZONE_RADIUS;
            if (offsetX * offsetX + offsetZ * offsetZ > ZONE_RADIUS * ZONE_RADIUS) continue;

            int offsetY = random.nextInt(ZONE_DOWN + ZONE_UP + 1) - ZONE_DOWN;
            BlockPos pos = new BlockPos(centerX + offsetX, surfaceY + offsetY, centerZ + offsetZ);

            if (!isInsideWorld(world, pos)) continue;
            if (!isExposed(world, pos)) continue;

            BlockState state = world.getBlockState(pos);
            if (!canBecomeGravitin(state)) continue;

            world.setBlockState(pos, ModBlocks.GRAVITIN.getDefaultState(), Block.NOTIFY_ALL);
            converted++;
        }

        if (isNew && converted > 0) {
            data.setAnomalyCenter(centerX, centerZ);
            data.setAnomalyType(AnomalyType.GRAVITON);
        }

        return converted > 0;
    }

    /**
     * Выбирает центр пятна в колонке, где есть природный камень или грунт.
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

            if (canBecomeGravitin(world.getBlockState(pos))) {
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

        int converted = 0;
        boolean gravitinLeft = false;

        for (int y = surfaceY - ZONE_DOWN; y <= surfaceY + ZONE_UP; y++) {
            for (int dx = -ZONE_RADIUS; dx <= ZONE_RADIUS; dx++) {
                for (int dz = -ZONE_RADIUS; dz <= ZONE_RADIUS; dz++) {
                    if (dx * dx + dz * dz > ZONE_RADIUS * ZONE_RADIUS) continue;
                    BlockPos pos = new BlockPos(centerX + dx, y, centerZ + dz);
                    if (!isInsideWorld(world, pos)) continue;

                    BlockState state = world.getBlockState(pos);
                    if (!state.isOf(ModBlocks.GRAVITIN)) {
                        continue;
                    }

                    if (converted < MAX_BLOCKS_PER_ROLL) {
                        // Гравитин рассыпается в спрессованную породу
                        world.setBlockState(pos, ModBlocks.COMPRESSED_ROCK.getDefaultState(), Block.NOTIFY_ALL);
                        converted++;
                    } else {
                        gravitinLeft = true;
                    }
                }
            }
        }

        // Гравитина в зоне не осталось — аномалия погасла
        if (!gravitinLeft) {
            data.setAnomalyType(AnomalyType.NONE);
        }

        return converted > 0 || !gravitinLeft;
    }

    // ==============================
    // 🔧 ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ==============================
    private static int countGravitin(ServerWorld world, int centerX, int surfaceY, int centerZ) {
        int count = 0;

        for (int y = surfaceY - ZONE_DOWN; y <= surfaceY + ZONE_UP; y++) {
            for (int dx = -ZONE_RADIUS; dx <= ZONE_RADIUS; dx++) {
                for (int dz = -ZONE_RADIUS; dz <= ZONE_RADIUS; dz++) {
                    if (dx * dx + dz * dz > ZONE_RADIUS * ZONE_RADIUS) continue;
                    BlockPos pos = new BlockPos(centerX + dx, y, centerZ + dz);
                    if (!isInsideWorld(world, pos)) continue;

                    if (world.getBlockState(pos).isOf(ModBlocks.GRAVITIN)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    /**
     * Какие природные блоки схлопываются в гравитин.
     * Руды, дерево и песок намеренно не трогаем.
     */
    private static boolean canBecomeGravitin(BlockState state) {
        return state.isOf(Blocks.STONE)
                || state.isOf(Blocks.COBBLESTONE)
                || state.isOf(Blocks.DIRT)
                || state.isOf(Blocks.COARSE_DIRT)
                || state.isOf(Blocks.GRASS_BLOCK)
                || state.isOf(Blocks.GRANITE)
                || state.isOf(Blocks.DIORITE)
                || state.isOf(Blocks.ANDESITE)
                || state.isOf(Blocks.TUFF)
                || state.isOf(Blocks.DEEPSLATE)
                || state.isOf(Blocks.GRAVEL)
                || state.isOf(Blocks.CALCITE);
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
