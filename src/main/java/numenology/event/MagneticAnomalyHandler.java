package numenology.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import numenology.block.ModBlocks;
import numenology.block.NumenWorldState;
import numenology.effect.MagneticAnomalyStatusEffect;
import numenology.effect.ModEffects;
import numenology.energy.NumenChunkData;
import numenology.tag.ModTags;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 🧲 Воздействие магнитной аномалии на игроков.
 *
 *  - В радиусе 10 блоков от магнетитовой почвы/породы на игрока в металлической броне
 *    накладывается эффект MAGNETIC_ANOMALY_I/II/III нужной ступени:
 *      1 элемент   → I   (слабые дебафы и слабое притяжение)
 *      2 элемента  → II  (средние)
 *      3–4 элемента → III (сильнейшие)
 *  - Пока эффект активен, игрока тянет к ближайшему магнетитовому блоку,
 *    а если магнетита рядом нет — к ближайшему металлическому блоку.
 */
public class MagneticAnomalyHandler {

    private static final int SCAN_INTERVAL = 10;       // тиков между сканами мира
    private static final int EFFECT_DURATION = 80;     // длительность эффекта в тиках
    private static final int ANOMALY_RADIUS = 10;      // радиус поиска аномалии
    private static final double PULL_MIN_DISTANCE = 1.5;

    // 🎧 Интервалы фоновых звуков в тиках (20 тиков = 1 секунда)
    private static final int AMBIENT_SOUND_INTERVAL = 60; // гул аномалии — раз в 3 секунды
    private static final int PULL_SOUND_INTERVAL = 30;    // скрежет притяжения — раз в 1.5 секунды

    // 🧲 Собственные модификаторы скорости. Эффект их сам не навешивает:
    // так мы всегда можем снять и пересчитать состояние, не полагаясь на то,
    // что ваниль корректно уберёт модификатор при снятии эффекта.
    private static final UUID MOVEMENT_MODIFIER_ID = uuid("magnetic_anomaly_movement");
    private static final UUID ATTACK_MODIFIER_ID = uuid("magnetic_anomaly_attack");

    // Модификаторы, которые вешала старая реализация (у каждой ступени свой UUID).
    // Убираем их при сверке, чтобы вылечить игроков с «залипшей» скоростью.
    private static final List<UUID> LEGACY_MODIFIER_IDS = List.of(
            uuid("magnetic_anomaly_i_movement"),
            uuid("magnetic_anomaly_i_attack"),
            uuid("magnetic_anomaly_ii_movement"),
            uuid("magnetic_anomaly_ii_attack"),
            uuid("magnetic_anomaly_iii_movement"),
            uuid("magnetic_anomaly_iii_attack")
    );

    // Кэш целей притяжения: пересчитывается сканом, используется каждый тик
    private static final Map<UUID, PullTarget> pullTargets = new HashMap<>();

    // Какую ступень мы уже применили игроку (null — никакую).
    // Нужен, чтобы не дёргать атрибуты каждый скан без причины.
    private static final Map<UUID, MagneticAnomalyStatusEffect> appliedLevels = new HashMap<>();

    // Оставшиеся тики до следующего звука. Ключа нет — звук можно играть сразу.
    private static final Map<UUID, Integer> ambientSoundTimers = new HashMap<>();
    private static final Map<UUID, Integer> pullSoundTimers = new HashMap<>();

    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            boolean scanTick = tickCounter % SCAN_INTERVAL == 0;

            if (scanTick) {
                purgeOfflinePlayers(server.getPlayerManager().getPlayerList());
            }

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (scanTick) {
                    updateAnomalyState(player);
                }
                applyPull(player);
                tickSoundTimers(player.getUuid());
            }
        });
    }

    // ==============================
    // 🔍 СКАН ОКРУЖЕНИЯ
    // ==============================
    private static void updateAnomalyState(ServerPlayerEntity player) {
        UUID id = player.getUuid();

        if (player.isSpectator()) {
            clearAnomaly(player, id);
            return;
        }

        boolean hasEffect = MagneticAnomalyStatusEffect.activeOn(player) != null;

        // Быстрый фильтр: в обычных чанках без аномалии не сканируем мир вовсе
        if (!isNearAnomalousChunk(player) && !hasEffect) {
            pullTargets.remove(id);
            reconcileModifiers(player);
            return;
        }

        int armorPieces = countMagneticArmor(player);
        if (armorPieces == 0) {
            clearAnomaly(player, id);
            return;
        }

        ScanResult result = scanAround(player);

        // 🧲 Магнетит притягивает всегда, даже если металл ближе
        if (result.nearestMagnetite != null) {
            MagneticAnomalyStatusEffect level = levelFor(armorPieces);
            applyLevel(player, level);
            reconcileModifiers(player);

            PullTarget target = new PullTarget(
                    result.nearestMagnetite,
                    level.getPullStrength(),
                    level.getPullMaxSpeed()
            );
            pullTargets.put(id, target);
            showAnomaly(player, level, target);
            return;
        }

        // Магнетита рядом уже нет, но эффект ещё не выгорел — тянет к ближайшему металлу.
        // Ступень при этом не пересчитываем, чтобы не продлевать эффект на ходу.
        MagneticAnomalyStatusEffect active = MagneticAnomalyStatusEffect.activeOn(player);
        reconcileModifiers(player);
        if (active != null && result.nearestMetal != null) {
            PullTarget target = new PullTarget(
                    result.nearestMetal,
                    active.getPullStrength(),
                    active.getPullMaxSpeed()
            );
            pullTargets.put(id, target);
            showAnomaly(player, active, target);
            return;
        }

        clearAnomaly(player, id);
    }

    private static MagneticAnomalyStatusEffect levelFor(int armorPieces) {
        if (armorPieces >= 3) {
            return (MagneticAnomalyStatusEffect) ModEffects.MAGNETIC_ANOMALY_III;
        }
        if (armorPieces == 2) {
            return (MagneticAnomalyStatusEffect) ModEffects.MAGNETIC_ANOMALY_II;
        }
        return (MagneticAnomalyStatusEffect) ModEffects.MAGNETIC_ANOMALY_I;
    }

    private static void applyLevel(ServerPlayerEntity player, MagneticAnomalyStatusEffect level) {
        MagneticAnomalyStatusEffect previous = MagneticAnomalyStatusEffect.activeOn(player);

        // Снимаем другие ступени, чтобы на игроке всегда была только одна
        for (StatusEffect other : ModEffects.MAGNETIC_ANOMALY_LEVELS) {
            if (other != level) {
                player.removeStatusEffect(other);
            }
        }

        // showParticles = false: облачко зелья вокруг игрока не рисуем.
        // Свои искры аномалии уже дают нужный визуал, а ванильные партиклы
        // только мешают и выглядят как обычное зелье.
        player.addStatusEffect(new StatusEffectInstance(
                level,
                EFFECT_DURATION,
                0,
                false,
                false,
                true
        ));

        // Ступень сменилась (или аномалия только включилась) — короткий резонанс и вспышка
        if (previous != level) {
            playLevelChangeFx(player, level);
        }
    }

    /**
     * Резонанс при входе в аномалию или смене ступени.
     */
    private static void playLevelChangeFx(ServerPlayerEntity player, MagneticAnomalyStatusEffect level) {
        ServerWorld world = player.getServerWorld();
        int tier = level.getTier();

        world.spawnParticles(
                ParticleTypes.ELECTRIC_SPARK,
                player.getX(), player.getBodyY(0.5), player.getZ(),
                8 + tier * 4,
                0.6, 0.8, 0.6,
                0.05
        );

        player.playSound(
                SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE,
                SoundCategory.PLAYERS,
                0.6F + tier * 0.1F,
                tierPitch(tier)
        );
    }

    private static void clearAnomaly(ServerPlayerEntity player, UUID id) {
        pullTargets.remove(id);
        ambientSoundTimers.remove(id);
        pullSoundTimers.remove(id);
        for (StatusEffect level : ModEffects.MAGNETIC_ANOMALY_LEVELS) {
            player.removeStatusEffect(level);
        }
        reconcileModifiers(player);
    }

    // ==============================
    // ✨ ВИЗУАЛ И ЗВУК
    // ==============================

    /**
     * Каждые 10 тиков подсвечивает аномалию: искры вокруг игрока,
     * мерцание у источника притяжения и след между ними.
     */
    private static void showAnomaly(ServerPlayerEntity player,
                                    MagneticAnomalyStatusEffect level,
                                    PullTarget target) {
        spawnAnomalyParticles(player, level, target);
        playAmbientSound(player, level);
    }

    private static void spawnAnomalyParticles(ServerPlayerEntity player,
                                              MagneticAnomalyStatusEffect level,
                                              PullTarget target) {
        ServerWorld world = player.getServerWorld();
        int tier = level.getTier();

        double px = player.getX();
        double py = player.getBodyY(0.5);
        double pz = player.getZ();

        // Искры вокруг игрока: чем выше ступень, тем плотнее поле
        world.spawnParticles(
                ParticleTypes.ELECTRIC_SPARK,
                px, py, pz,
                2 + tier * 2,
                0.5, 0.7, 0.5,
                0.02
        );

        double tx = target.pos().getX() + 0.5;
        double ty = target.pos().getY() + 0.5;
        double tz = target.pos().getZ() + 0.5;

        // Мерцание у самого источника притяжения
        world.spawnParticles(
                ParticleTypes.ELECTRIC_SPARK,
                tx, ty, tz,
                1 + tier,
                0.3, 0.3, 0.3,
                0.01
        );
        if (tier >= 3) {
            world.spawnParticles(
                    ParticleTypes.SMOKE,
                    tx, ty + 0.3, tz,
                    2,
                    0.25, 0.2, 0.25,
                    0.01
            );
        }

        double dx = tx - px;
        double dy = ty - py;
        double dz = tz - pz;

        // Искры вдоль линии притяжения — видно, куда именно тянет
        if (dx * dx + dy * dy + dz * dz > 4.0) {
            int points = 2 + tier;
            for (int i = 1; i <= points; i++) {
                double f = i / (double) (points + 1);
                world.spawnParticles(
                        ParticleTypes.ELECTRIC_SPARK,
                        px + dx * f, py + dy * f, pz + dz * f,
                        1,
                        0.05, 0.05, 0.05,
                        0.0
                );
            }
        }
    }

    /**
     * Низкий гул аномалии. Слышит только носитель эффекта.
     */
    private static void playAmbientSound(ServerPlayerEntity player, MagneticAnomalyStatusEffect level) {
        UUID id = player.getUuid();
        if (!soundReady(ambientSoundTimers, id)) return;

        ambientSoundTimers.put(id, AMBIENT_SOUND_INTERVAL);

        int tier = level.getTier();
        player.playSound(
                SoundEvents.BLOCK_BEACON_AMBIENT,
                SoundCategory.AMBIENT,
                0.25F + (tier - 1) * 0.1F,
                tierPitch(tier)
        );
    }

    /**
     * Тихий «скрежет» при фактическом притяжении — только когда игрока действительно тянет.
     */
    private static void playPullSound(ServerPlayerEntity player) {
        UUID id = player.getUuid();
        if (!soundReady(pullSoundTimers, id)) return;

        pullSoundTimers.put(id, PULL_SOUND_INTERVAL);

        player.playSound(
                SoundEvents.BLOCK_LODESTONE_STEP,
                SoundCategory.PLAYERS,
                0.12F,
                0.5F
        );
    }

    /**
     * Чем выше ступень, тем ниже и тяжелее звук: 0.6 / 0.5 / 0.4.
     */
    private static float tierPitch(int tier) {
        return 0.7F - tier * 0.1F;
    }

    private static boolean soundReady(Map<UUID, Integer> timers, UUID id) {
        Integer left = timers.get(id);
        return left == null || left <= 0;
    }

    private static void tickSoundTimers(UUID id) {
        decrementTimer(ambientSoundTimers, id);
        decrementTimer(pullSoundTimers, id);
    }

    private static void decrementTimer(Map<UUID, Integer> timers, UUID id) {
        Integer left = timers.get(id);
        if (left == null) return;

        if (left <= 1) {
            timers.remove(id);
        } else {
            timers.put(id, left - 1);
        }
    }

    // ==============================
    // ⚙ МОДИФИКАТОРЫ СКОРОСТИ
    // ==============================

    /**
     * Приводит модификаторы движения/атаки к состоянию «активна ровно одна ступень
     * аномалии или ни одной». Сверяемся с фактическим набором эффектов на игроке,
     * поэтому переживаем и молоко, и /effect clear, и естественное истечение.
     */
    private static void reconcileModifiers(ServerPlayerEntity player) {
        UUID id = player.getUuid();
        MagneticAnomalyStatusEffect desired = MagneticAnomalyStatusEffect.activeOn(player);

        // Уже в нужном состоянии — атрибуты не трогаем
        if (appliedLevels.containsKey(id) && appliedLevels.get(id) == desired) {
            return;
        }
        appliedLevels.put(id, desired);

        EntityAttributeInstance movement = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        EntityAttributeInstance attack = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_SPEED);

        removeModifiers(movement);
        removeModifiers(attack);

        if (desired == null) {
            return;
        }

        if (movement != null) {
            movement.addTemporaryModifier(new EntityAttributeModifier(
                    MOVEMENT_MODIFIER_ID,
                    "numenology.magnetic_anomaly.movement",
                    desired.getMovementSlow(),
                    EntityAttributeModifier.Operation.MULTIPLY_TOTAL
            ));
        }
        if (attack != null) {
            attack.addTemporaryModifier(new EntityAttributeModifier(
                    ATTACK_MODIFIER_ID,
                    "numenology.magnetic_anomaly.attack",
                    desired.getAttackSlow(),
                    EntityAttributeModifier.Operation.MULTIPLY_TOTAL
            ));
        }
    }

    /**
     * Снимает и наш собственный модификатор, и все «наследные» от старой реализации.
     */
    private static void removeModifiers(EntityAttributeInstance instance) {
        if (instance == null) {
            return;
        }
        instance.removeModifier(MOVEMENT_MODIFIER_ID);
        instance.removeModifier(ATTACK_MODIFIER_ID);

        for (UUID legacy : LEGACY_MODIFIER_IDS) {
            instance.removeModifier(legacy);
        }
    }

    private static boolean isNearAnomalousChunk(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        ChunkPos center = player.getChunkPos();
        NumenWorldState state = NumenWorldState.get(world);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int chunkX = center.x + dx;
                int chunkZ = center.z + dz;

                if (!world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) continue;

                NumenChunkData data = state.getChunkIfPresent(new ChunkPos(chunkX, chunkZ));
                if (data != null && data.hasMagneticAnomaly()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Один проход по кубу вокруг игрока: ищем ближайший магнетит и ближайший металл.
     * Магнетит имеет приоритет как цель притяжения.
     */
    private static ScanResult scanAround(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        BlockPos center = player.getBlockPos();

        BlockPos nearestMagnetite = null;
        double bestMagnetiteDist = Double.MAX_VALUE;
        BlockPos nearestMetal = null;
        double bestMetalDist = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.iterate(
                center.add(-ANOMALY_RADIUS, -ANOMALY_RADIUS, -ANOMALY_RADIUS),
                center.add(ANOMALY_RADIUS, ANOMALY_RADIUS, ANOMALY_RADIUS))) {

            BlockState state = world.getBlockState(pos);
            double distance = pos.getSquaredDistance(center);

            if (state.isOf(ModBlocks.MAGNETITE_SOIL) || state.isOf(ModBlocks.MAGNETITE_ROCK)) {
                if (distance < bestMagnetiteDist) {
                    bestMagnetiteDist = distance;
                    nearestMagnetite = pos.toImmutable();
                }
            } else if (state.isIn(ModTags.Blocks.MAGNETIC_BLOCKS)) {
                if (distance < bestMetalDist) {
                    bestMetalDist = distance;
                    nearestMetal = pos.toImmutable();
                }
            }
        }

        return new ScanResult(nearestMagnetite, nearestMetal);
    }

    // ==============================
    // 🧲 ПРИТЯЖЕНИЕ
    // ==============================
    private static void applyPull(ServerPlayerEntity player) {
        PullTarget target = pullTargets.get(player.getUuid());
        if (target == null) return;
        if (MagneticAnomalyStatusEffect.activeOn(player) == null) return;
        if (player.isSpectator() || player.getAbilities().flying) return;

        Vec3d velocity = player.getVelocity();
        double speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        if (speed >= target.maxSpeed()) return;

        double dx = (target.pos().getX() + 0.5) - player.getX();
        double dz = (target.pos().getZ() + 0.5) - player.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < PULL_MIN_DISTANCE) return;

        player.addVelocity(
                (dx / horizontal) * target.strength(),
                0.0,
                (dz / horizontal) * target.strength()
        );
        player.velocityModified = true;

        playPullSound(player);
    }

    // ==============================
    // 🛡 БРОНЯ
    // ==============================
    private static int countMagneticArmor(ServerPlayerEntity player) {
        int count = 0;
        for (ItemStack stack : player.getArmorItems()) {
            if (!stack.isEmpty() && stack.isIn(ModTags.Items.MAGNETIC_ARMOR)) {
                count++;
            }
        }
        return count;
    }

    private static void purgeOfflinePlayers(Iterable<ServerPlayerEntity> onlinePlayers) {
        Set<UUID> online = new HashSet<>();
        for (ServerPlayerEntity player : onlinePlayers) {
            online.add(player.getUuid());
        }
        pullTargets.keySet().removeIf(uuid -> !online.contains(uuid));
        appliedLevels.keySet().removeIf(uuid -> !online.contains(uuid));
        ambientSoundTimers.keySet().removeIf(uuid -> !online.contains(uuid));
        pullSoundTimers.keySet().removeIf(uuid -> !online.contains(uuid));
    }

    private static UUID uuid(String key) {
        return UUID.nameUUIDFromBytes(("numenology:" + key).getBytes(StandardCharsets.UTF_8));
    }

    private record ScanResult(BlockPos nearestMagnetite, BlockPos nearestMetal) {
    }

    private record PullTarget(BlockPos pos, double strength, double maxSpeed) {
    }
}
