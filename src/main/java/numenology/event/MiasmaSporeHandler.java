package numenology.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import numenology.block.NumenWorldState;
import numenology.energy.NumenChunkData;
import org.joml.Vector3f;

/**
 * ☠ Визуал заражённых чанков: редкие споры вокруг игрока.
 *
 * Миазма выше {@link #MIASMA_THRESHOLD} считается заражением: в чанке
 * начинают всплывать зелёно-бирюзовые пылинки. Частицы создаёт сервер
 * ({@link ServerWorld#spawnParticles}) и рассылает их клиентам в радиусе ~22 блоков.
 *
 * Код намеренно не ссылается ни на один класс {@code net.minecraft.client.*}:
 * на выделенном сервере такой хендлер загружается и работает штатно,
 * по тому же принципу, что аномалии «Магнит» и «Гравитон».
 *
 * Плотность растёт с миазмой: у порога спора появляется примерно раз в секунду,
 * при 100 — примерно раз в 0,4 секунды. Позиция всегда внутри заражённого чанка,
 * поэтому на границе с чистым соседом частицы не «протекают».
 */
public final class MiasmaSporeHandler {

    private static final int MIASMA_THRESHOLD = 70;
    private static final int CHECK_INTERVAL = 5;       // тиков между проверками (0,25 сек)

    private static final double MIN_SPAWN_RADIUS = 3.0;
    private static final double SPAWN_RADIUS = 9.0;    // горизонтальный разброс вокруг игрока
    private static final double VERTICAL_SPREAD = 4.0; // вверх/вниз от уровня игрока
    private static final int PLACE_ATTEMPTS = 6;       // попыток найти воздух в чанке

    // Цвета спор: основной бирюзовый и чуть более зелёный — для «живости» облака
    private static final Vector3f SPORE_TEAL = new Vector3f(0.18F, 0.78F, 0.58F);
    private static final Vector3f SPORE_GREEN = new Vector3f(0.24F, 0.82F, 0.46F);
    private static final float SPORE_SCALE = 1.8F;

    private static int tickCounter = 0;

    private MiasmaSporeHandler() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % CHECK_INTERVAL != 0) return;

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                spawnSpores(player);
            }
        });
    }

    private static void spawnSpores(ServerPlayerEntity player) {
        if (player.isSpectator()) return;

        ServerWorld world = player.getServerWorld();
        NumenWorldState state = NumenWorldState.get(world);

        // Чанки с миазмой уже существуют в состоянии мира: их создают механизмы.
        // Если записи нет — чанк чистый, и трогать его незачем.
        NumenChunkData chunk = state.getChunkIfPresent(player.getChunkPos());
        if (chunk == null) return;

        int miasma = chunk.getMiasma();
        if (miasma <= MIASMA_THRESHOLD) return;

        // Шанс за проверку: у порога ~20%, при 100 — ~60%
        float chance = 0.20F + (miasma - MIASMA_THRESHOLD) / 30.0F * 0.40F;
        if (world.random.nextFloat() > chance) return;

        spawnSporeInChunk(world, player);
    }

    private static void spawnSporeInChunk(ServerWorld world, ServerPlayerEntity player) {
        ChunkPos chunkPos = player.getChunkPos();

        for (int attempt = 0; attempt < PLACE_ATTEMPTS; attempt++) {
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            double distance = MIN_SPAWN_RADIUS
                    + world.random.nextDouble() * (SPAWN_RADIUS - MIN_SPAWN_RADIUS);

            double x = player.getX() + Math.cos(angle) * distance;
            double z = player.getZ() + Math.sin(angle) * distance;
            double y = player.getY()
                    + (world.random.nextDouble() - 0.5) * 2.0 * VERTICAL_SPREAD;

            BlockPos pos = BlockPos.ofFloored(x, y, z);

            // Оставляем спору строго в заражённом чанке игрока
            if ((pos.getX() >> 4) != chunkPos.x || (pos.getZ() >> 4) != chunkPos.z) continue;
            if (!world.isAir(pos)) continue;

            DustParticleEffect spore = new DustParticleEffect(
                    world.random.nextBoolean() ? SPORE_TEAL : SPORE_GREEN,
                    SPORE_SCALE
            );

            // Одна частица за раз — визуал должен оставаться редким и тихим
            world.spawnParticles(spore, x, y, z, 1, 0.15, 0.15, 0.15, 0.0);
            return;
        }
    }
}
