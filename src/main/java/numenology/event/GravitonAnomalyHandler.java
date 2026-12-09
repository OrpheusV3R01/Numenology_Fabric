package numenology.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import numenology.block.ModBlocks;
import numenology.block.NumenWorldState;
import numenology.effect.GravitonStatusEffect;
import numenology.effect.ModEffects;
import numenology.energy.NumenChunkData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 🌀 Воздействие аномалии «Гравитон» на игроков и сущности.
 *
 * Поле антигравитации:
 *  - I   — край поля: падение медленнее, прыжок немного выше;
 *  - II  — ближняя зона: то же, но сильнее;
 *  - III — ядро коллапса: сильное гашение падения и периодический рывок вверх.
 *
 * Ступень определяется расстоянием до ближайшего блока гравитина, а не экипировкой:
 * поле исходит от самого пятна.
 *
 * Одна логика на всё поле — потеря веса:
 *  - предметы падают медленно, а у самого ядра слегка всплывают и зависают;
 *  - снаряды теряют часть гравитации (×0.5 / ×0.3 / ×0.1), но вверх не улетают;
 *  - живые сущности падают медленнее; прыжок и рывки — только у игрока.
 * Горизонтального притяжения к пятну нет: это антигравитация, а не колодец.
 *
 * Вся физика считается вручную, чтобы при выходе из зоны не оставалось
 * «залипших» скоростей.
 */
public class GravitonAnomalyHandler {

    private static final int SCAN_INTERVAL = 10;          // тиков между сканами мира
    private static final int ENTITY_SCAN_INTERVAL = 5;    // тиков между сканами сущностей
    private static final int EFFECT_DURATION = 80;        // длительность эффекта в тиках
    private static final double FIELD_RADIUS = 18.0;      // радиус поиска гравитина
    private static final double TIER_III_RADIUS = 5.0;    // ядро поля
    private static final double TIER_II_RADIUS = 10.0;    // ближняя зона

    // 🎧 Фоновый гул поля — раз в 3 секунды
    private static final int AMBIENT_SOUND_INTERVAL = 60;

    // Сколько тиков сущность считается «в поле» после последнего скана
    private static final int ENTITY_MEMORY_TICKS = 20;

    // Добавка к вертикальной скорости снаряда за тик — компенсирует часть гравитации.
    // Ванильная гравитация стрелы ≈ 0.05 за тик, отсюда остаток:
    // I — 50%, II — 30%, III — 10%. Выше 0.045 не поднимаем, иначе снаряд начнёт взлетать.
    private static final double[] PROJECTILE_GRAVITY_COUNTER = {0.025, 0.035, 0.045};

    // Предметы: гашение падения и лёгкий подъём у самого ядра
    private static final double ITEM_FALL_DAMP = 0.80;
    private static final double ITEM_CORE_LIFT = 0.008;
    private static final double CORE_LIFT_RADIUS = 3.0;
    private static final double CORE_LIFT_HEIGHT = 2.5;

    private static final Map<UUID, BlockPos> anchors = new HashMap<>();
    private static final Map<UUID, Integer> ambientSoundTimers = new HashMap<>();
    private static final Map<UUID, Integer> yankTimers = new HashMap<>();
    private static final Map<UUID, Boolean> wasOnGround = new HashMap<>();

    // Сущности, попавшие в поле: обновляется сканом, физика — каждый тик
    private static final Map<UUID, Affected> affectedEntities = new HashMap<>();

    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            boolean scanTick = tickCounter % SCAN_INTERVAL == 0;
            boolean entityScanTick = tickCounter % ENTITY_SCAN_INTERVAL == 0;

            if (scanTick) {
                purgeOfflinePlayers(server.getPlayerManager().getPlayerList());
            }

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (scanTick) {
                    updateFieldState(player);
                }

                GravitonStatusEffect level = GravitonStatusEffect.activeOn(player);
                if (level != null) {
                    applyPlayerPhysics(player, level);
                } else {
                    wasOnGround.put(player.getUuid(), player.isOnGround());
                }

                decrementTimer(ambientSoundTimers, player.getUuid());
                decrementTimer(yankTimers, player.getUuid());
            }

            if (entityScanTick) {
                refreshAffectedEntities(server);
            }
            tickAffectedEntities();
        });
    }

    // ==============================
    // 🔍 СКАН ОКРУЖЕНИЯ
    // ==============================
    private static void updateFieldState(ServerPlayerEntity player) {
        UUID id = player.getUuid();

        if (player.isSpectator()) {
            clearField(player, id);
            return;
        }

        boolean hasEffect = GravitonStatusEffect.activeOn(player) != null;

        // Быстрый фильтр: в обычных чанках без аномалии не сканируем мир вовсе
        if (!isNearAnomalousChunk(player) && !hasEffect) {
            anchors.remove(id);
            return;
        }

        BlockPos nearest = findNearestGravitin(player);
        if (nearest == null) {
            clearField(player, id);
            return;
        }

        double distanceSq = nearest.getSquaredDistance(player.getBlockPos());
        if (distanceSq > FIELD_RADIUS * FIELD_RADIUS) {
            clearField(player, id);
            return;
        }

        GravitonStatusEffect level = levelForDistance(distanceSq);
        applyLevel(player, level);

        anchors.put(id, nearest);
        showField(player, level, nearest);
    }

    private static GravitonStatusEffect levelForDistance(double distanceSq) {
        if (distanceSq <= TIER_III_RADIUS * TIER_III_RADIUS) {
            return (GravitonStatusEffect) ModEffects.GRAVITON_III;
        }
        if (distanceSq <= TIER_II_RADIUS * TIER_II_RADIUS) {
            return (GravitonStatusEffect) ModEffects.GRAVITON_II;
        }
        return (GravitonStatusEffect) ModEffects.GRAVITON_I;
    }

    private static void applyLevel(ServerPlayerEntity player, GravitonStatusEffect level) {
        GravitonStatusEffect previous = GravitonStatusEffect.activeOn(player);

        // На игроке всегда ровно одна ступень
        for (StatusEffect other : ModEffects.GRAVITON_LEVELS) {
            if (other != level) {
                player.removeStatusEffect(other);
            }
        }

        player.addStatusEffect(new StatusEffectInstance(
                level,
                EFFECT_DURATION,
                0,
                false,
                false,
                true
        ));

        if (previous != level) {
            playLevelChangeFx(player, level);
        }
    }

    private static void clearField(ServerPlayerEntity player, UUID id) {
        anchors.remove(id);
        ambientSoundTimers.remove(id);
        yankTimers.remove(id);
        for (StatusEffect level : ModEffects.GRAVITON_LEVELS) {
            player.removeStatusEffect(level);
        }
    }

    private static BlockPos findNearestGravitin(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        BlockPos center = player.getBlockPos();
        int radius = (int) Math.ceil(FIELD_RADIUS);

        BlockPos nearest = null;
        double bestDistance = FIELD_RADIUS * FIELD_RADIUS;

        for (BlockPos pos : BlockPos.iterate(
                center.add(-radius, -radius, -radius),
                center.add(radius, radius, radius))) {

            BlockState state = world.getBlockState(pos);
            if (!state.isOf(ModBlocks.GRAVITIN)) continue;

            double distance = pos.getSquaredDistance(center);
            if (distance < bestDistance) {
                bestDistance = distance;
                nearest = pos.toImmutable();
            }
        }
        return nearest;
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
                if (data != null && data.hasGravitonAnomaly()) {
                    return true;
                }
            }
        }
        return false;
    }

    // ==============================
    // 👤 ФИЗИКА ИГРОКА
    // ==============================
    private static void applyPlayerPhysics(ServerPlayerEntity player, GravitonStatusEffect level) {
        UUID id = player.getUuid();
        boolean onGround = player.isOnGround();
        boolean wasGrounded = Boolean.TRUE.equals(wasOnGround.get(id));
        wasOnGround.put(id, onGround);

        if (player.isSpectator()
                || player.getAbilities().flying
                || player.isFallFlying()
                || player.isUsingRiptide()
                || player.isTouchingWater()
                || player.isInLava()) {
            return;
        }

        Vec3d velocity = player.getVelocity();
        boolean changed = false;

        // Прыжок: только что оторвались от земли и двигаемся вверх
        if (!onGround && wasGrounded && velocity.y > 0.05) {
            velocity = new Vec3d(velocity.x, velocity.y + level.getJumpBoost(), velocity.z);
            changed = true;
        }

        // Падение: гасим вертикальную скорость
        if (!onGround && velocity.y < 0) {
            velocity = new Vec3d(velocity.x, velocity.y * level.getFallDamp(), velocity.z);
            changed = true;
        }

        if (changed) {
            player.setVelocity(velocity);
            player.velocityModified = true;
        }

        // Рывок вверх на III ступени
        if (level.getYankStrength() > 0 && timerReady(yankTimers, id)) {
            player.addVelocity(0.0, level.getYankStrength(), 0.0);
            player.velocityModified = true;
            yankTimers.put(id, level.getYankInterval());
            playYankFx(player, level);
        }
    }

    // ==============================
    // 📦 СУЩНОСТИ В ПОЛЕ
    // ==============================
    private static void refreshAffectedEntities(net.minecraft.server.MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            GravitonStatusEffect level = GravitonStatusEffect.activeOn(player);
            if (level == null) continue;

            BlockPos anchor = anchors.get(player.getUuid());
            if (anchor == null) continue;

            ServerWorld world = player.getServerWorld();
            Box box = player.getBoundingBox().expand(FIELD_RADIUS);

            List<Entity> entities = world.getOtherEntities(
                    player,
                    box,
                    entity -> entity instanceof ItemEntity
                            || entity instanceof PersistentProjectileEntity
                            || entity instanceof LivingEntity
            );

            for (Entity entity : entities) {
                affectedEntities.put(entity.getUuid(), new Affected(
                        entity,
                        level.getTier(),
                        anchor,
                        ENTITY_MEMORY_TICKS
                ));
            }
        }
    }

    private static void tickAffectedEntities() {
        Iterator<Map.Entry<UUID, Affected>> iterator = affectedEntities.entrySet().iterator();

        while (iterator.hasNext()) {
            Affected affected = iterator.next().getValue();
            Entity entity = affected.entity;

            if (affected.ticksLeft <= 0 || entity.isRemoved() || !entity.isAlive()) {
                iterator.remove();
                continue;
            }
            affected.ticksLeft--;

            if (!(entity.getWorld() instanceof ServerWorld)) {
                iterator.remove();
                continue;
            }

            applyEntityPhysics(entity, affected);
        }
    }

    private static void applyEntityPhysics(Entity entity, Affected affected) {
        // Игроков ведёт их собственный эффект. Если тронуть их здесь,
        // гашение падения применится дважды.
        if (entity instanceof ServerPlayerEntity) {
            return;
        }

        Vec3d velocity = entity.getVelocity();

        if (entity instanceof ItemEntity) {
            // Предметы теряют вес: падают медленно, у самого ядра слегка всплывают
            if (entity.isOnGround()) {
                return;
            }

            double vy = velocity.y;
            if (vy < 0) {
                vy *= ITEM_FALL_DAMP;
            }
            if (isNearCore(entity, affected.anchor)) {
                vy += ITEM_CORE_LIFT;
            }

            entity.setVelocity(velocity.x, vy, velocity.z);
            entity.velocityModified = true;
            return;
        }

        if (entity instanceof PersistentProjectileEntity) {
            // Застрявшая стрела стоит на месте. Добавка к нулевой скорости
            // заставила бы её дёргаться в блоке, поэтому такие снаряды пропускаем.
            // В воде и лаве физика снаряда своя — туда не лезем.
            if (velocity.lengthSquared() < 1.0E-4 || entity.isTouchingWater() || entity.isInLava()) {
                return;
            }

            double counter = PROJECTILE_GRAVITY_COUNTER[Math.min(affected.tier, 3) - 1];
            entity.setVelocity(velocity.x, velocity.y + counter, velocity.z);
            entity.velocityModified = true;
            return;
        }

        if (entity instanceof LivingEntity living) {
            // Живые сущности только теряют вес: прыжок и рывки — привилегия игрока
            if (entity.isOnGround()
                    || living.isTouchingWater()
                    || living.isInLava()
                    || living.isFallFlying()
                    || velocity.y >= 0) {
                return;
            }

            entity.setVelocity(velocity.x, velocity.y * fallDampForTier(affected.tier), velocity.z);
            entity.velocityModified = true;
        }
    }

    /**
     * Близко ли к ядру поля: подъём работает только рядом с гравитином
     * и только до высоты ядра + пара блоков, иначе предметы улетят в небо.
     */
    private static boolean isNearCore(Entity entity, BlockPos anchor) {
        double dx = entity.getX() - (anchor.getX() + 0.5);
        double dy = entity.getY() - (anchor.getY() + 0.5);
        double dz = entity.getZ() - (anchor.getZ() + 0.5);

        if (dy > CORE_LIFT_HEIGHT) {
            return false;
        }
        return dx * dx + dy * dy + dz * dz <= CORE_LIFT_RADIUS * CORE_LIFT_RADIUS;
    }

    /**
     * Множитель падения для живых сущностей берём из самих эффектов —
     * чтобы мобы не разъезжались с игроком при подкрутке баланса.
     */
    private static double fallDampForTier(int tier) {
        GravitonStatusEffect level = switch (tier) {
            case 1 -> (GravitonStatusEffect) ModEffects.GRAVITON_I;
            case 2 -> (GravitonStatusEffect) ModEffects.GRAVITON_II;
            default -> (GravitonStatusEffect) ModEffects.GRAVITON_III;
        };
        return level.getFallDamp();
    }

    // ==============================
    // ✨ ВИЗУАЛ И ЗВУК
    // ==============================
    private static void showField(ServerPlayerEntity player,
                                  GravitonStatusEffect level,
                                  BlockPos anchor) {
        spawnFieldParticles(player.getServerWorld(), level, anchor);
        playAmbientSound(player, level);
    }

    private static void spawnFieldParticles(ServerWorld world,
                                            GravitonStatusEffect level,
                                            BlockPos anchor) {
        int tier = level.getTier();

        double ax = anchor.getX() + 0.5;
        double ay = anchor.getY() + 0.5;
        double az = anchor.getZ() + 0.5;

        // Бирюзовые частицы, стягивающиеся к гравитину
        world.spawnParticles(
                ParticleTypes.SCULK_SOUL,
                ax, ay, az,
                2 + tier,
                0.6, 0.6, 0.6,
                0.01
        );

    }

    private static void playAmbientSound(ServerPlayerEntity player, GravitonStatusEffect level) {
        UUID id = player.getUuid();
        if (!timerReady(ambientSoundTimers, id)) return;

        ambientSoundTimers.put(id, AMBIENT_SOUND_INTERVAL);

        int tier = level.getTier();
        player.playSound(
                SoundEvents.BLOCK_PORTAL_AMBIENT,
                SoundCategory.AMBIENT,
                0.10F + tier * 0.04F,
                0.6F - tier * 0.05F
        );
    }

    private static void playLevelChangeFx(ServerPlayerEntity player, GravitonStatusEffect level) {
        ServerWorld world = player.getServerWorld();
        int tier = level.getTier();

        world.spawnParticles(
                ParticleTypes.SOUL_FIRE_FLAME,
                player.getX(), player.getBodyY(0.5), player.getZ(),
                6 + tier * 4,
                0.5, 0.7, 0.5,
                0.05
        );

        player.playSound(
                SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value(),
                SoundCategory.PLAYERS,
                0.30F + tier * 0.08F,
                1.2F - tier * 0.15F
        );
    }

    private static void playYankFx(ServerPlayerEntity player, GravitonStatusEffect level) {
        ServerWorld world = player.getServerWorld();

        // Бирюзовые искры снизу вверх — видно, что игрока подбросило поле
        world.spawnParticles(
                ParticleTypes.SOUL_FIRE_FLAME,
                player.getX(), player.getY() + 0.1, player.getZ(),
                10,
                0.35, 0.1, 0.35,
                0.12
        );

        player.playSound(
                SoundEvents.ITEM_TRIDENT_RIPTIDE_1,
                SoundCategory.PLAYERS,
                0.35F,
                0.8F
        );
    }

    // ==============================
    // 🔧 ТАЙМЕРЫ И ОЧИСТКА
    // ==============================
    private static boolean timerReady(Map<UUID, Integer> timers, UUID id) {
        Integer left = timers.get(id);
        return left == null || left <= 0;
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

    private static void purgeOfflinePlayers(Iterable<ServerPlayerEntity> onlinePlayers) {
        Set<UUID> online = new HashSet<>();
        for (ServerPlayerEntity player : onlinePlayers) {
            online.add(player.getUuid());
        }
        anchors.keySet().removeIf(uuid -> !online.contains(uuid));
        ambientSoundTimers.keySet().removeIf(uuid -> !online.contains(uuid));
        yankTimers.keySet().removeIf(uuid -> !online.contains(uuid));
        wasOnGround.keySet().removeIf(uuid -> !online.contains(uuid));
    }

    /**
     * Сущность, которую держит поле. Тик-счётчик продлевается сканом,
     * поэтому сущность «выпадает» из поля через секунду после выхода из радиуса.
     */
    private static final class Affected {
        private final Entity entity;
        private final int tier;
        private final BlockPos anchor;
        private int ticksLeft;

        private Affected(Entity entity, int tier, BlockPos anchor, int ticksLeft) {
            this.entity = entity;
            this.tier = tier;
            this.anchor = anchor;
            this.ticksLeft = ticksLeft;
        }
    }
}
