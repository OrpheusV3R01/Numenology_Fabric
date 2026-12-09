package numenology.client;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import numenology.block.ModBlocks;
import numenology.effect.MagneticAnomalyStatusEffect;

/**
 * 🧲 Клиентский кэш «игрок находится в магнитной аномалии».
 *
 * Сервер знает об аномалии через {@link numenology.energy.NumenChunkData},
 * но клиенту эти данные не приходят. Поэтому зону определяем локально
 * по тем же признакам, что и сервер:
 *   - на игроке уже висит эффект одной из ступеней; либо
 *   - в радиусе {@link #ANOMALY_RADIUS} есть магнетитовая почва или порода.
 *
 * Скан куба не бесплатный, поэтому он выполняется раз в {@link #CHECK_INTERVAL}
 * тиков, а потребители (например, компас) читают готовый флаг.
 */
public final class ClientAnomalyZone {

    private static final int ANOMALY_RADIUS = 10;
    private static final int CHECK_INTERVAL = 20; // раз в секунду

    // 0 — вне аномалии, 1..3 — ступень поля
    private static int tier = 0;
    private static int tickCounter = 0;

    private ClientAnomalyZone() {
    }

    public static void tick(MinecraftClient client) {
        if (++tickCounter < CHECK_INTERVAL) {
            return;
        }
        tickCounter = 0;

        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;

        if (world == null || player == null) {
            tier = 0;
            return;
        }

        MagneticAnomalyStatusEffect anomaly = MagneticAnomalyStatusEffect.activeOn(player);
        if (anomaly != null) {
            // Эффект уже посчитан сервером по количеству металлической брони
            tier = anomaly.getTier();
        } else if (hasMagnetiteNearby(world, player)) {
            // Поле есть, но броня ещё не тянет — слабейшая ступень
            tier = 1;
        } else {
            tier = 0;
        }
    }

    /**
     * Игрок в зоне аномалии: рядом магнетит или уже действует эффект.
     */
    public static boolean isInside() {
        return tier > 0;
    }

    /**
     * Ступень аномалии: 0 — вне зоны, 1..3 — сила поля.
     */
    public static int getTier() {
        return tier;
    }

    private static boolean hasMagnetiteNearby(ClientWorld world, ClientPlayerEntity player) {
        BlockPos center = player.getBlockPos();

        for (BlockPos pos : BlockPos.iterate(
                center.add(-ANOMALY_RADIUS, -ANOMALY_RADIUS, -ANOMALY_RADIUS),
                center.add(ANOMALY_RADIUS, ANOMALY_RADIUS, ANOMALY_RADIUS))) {

            BlockState state = world.getBlockState(pos);
            if (state.isOf(ModBlocks.MAGNETITE_SOIL) || state.isOf(ModBlocks.MAGNETITE_ROCK)) {
                return true;
            }
        }
        return false;
    }
}
