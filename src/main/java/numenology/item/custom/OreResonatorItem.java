package numenology.item.custom;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import numenology.effect.ModEffects;
import numenology.util.ResonatorHelper;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.Set;

public class OreResonatorItem extends Item {
    public static final String TARGET_KEY = "TargetBlock";
    private static final int SCAN_RADIUS = 16;
    private static final int OVERLOAD_THRESHOLD = 32;

    public OreResonatorItem(Settings settings) {
        super(settings.maxCount(1));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        NbtCompound nbt = stack.getOrCreateNbt();
        if (!nbt.contains(TARGET_KEY)) {
            user.sendMessage(Text.translatable("message.numenology.resonator.uncalibrated").formatted(Formatting.GRAY), true);
            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.PLAYERS, 0.6F, 1.2F);
            return TypedActionResult.fail(stack);
        }

        Identifier blockId = new Identifier(nbt.getString(TARGET_KEY));
        Block targetBlock = Registries.BLOCK.get(blockId);

        if (targetBlock == Blocks.AIR) {
            return TypedActionResult.fail(stack);
        }

        Set<Block> targetBlocks = ResonatorHelper.getMatchingBlocks(targetBlock);
        ServerWorld serverWorld = (ServerWorld) world;
        BlockPos playerPos = user.getBlockPos();

        // 1. Проверка на контузию (акустический резонансный перегруз)
        int localDensity = countNearbyBlocks(serverWorld, playerPos, targetBlocks, 4);
        if (localDensity >= OVERLOAD_THRESHOLD) {
            triggerConcussion(user, serverWorld);
            user.getItemCooldownManager().set(this, 160);
            return TypedActionResult.consume(stack);
        }

        // 2. Сканирование окружения и поиск ближайшей жилы
        BlockPos nearest = findNearestBlock(serverWorld, playerPos, targetBlocks, SCAN_RADIUS);

        if (nearest != null) {
            spawnResonanceTrail(serverWorld, user.getEyePos(), Vec3d.ofCenter(nearest));
            serverWorld.playSound(null, playerPos, SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), SoundCategory.PLAYERS, 1.2F, 1.4F);
            serverWorld.playSound(null, playerPos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 0.8F);
        } else {
            serverWorld.playSound(null, playerPos, SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, SoundCategory.PLAYERS, 0.8F, 0.5F);
        }

        user.getItemCooldownManager().set(this, 40);
        return TypedActionResult.success(stack);
    }

    private void triggerConcussion(PlayerEntity player, ServerWorld world) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.0F, 0.6F);
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.2F, 0.5F);

        // Накладываем ТОЛЬКО Контузию на 8 секунд (160 тиков).
        // showParticles = false: визуал контузии дают собственные эффекты камеры,
        // ванильное облачко зелья только мешает.
        player.addStatusEffect(new StatusEffectInstance(ModEffects.CONCUSSION, 160, 0, false, false, true));

        player.sendMessage(Text.translatable("message.numenology.resonator.overload").formatted(Formatting.DARK_RED, Formatting.BOLD), true);
    }

    private int countNearbyBlocks(ServerWorld world, BlockPos center, Set<Block> targets, int radius) {
        int count = 0;
        for (BlockPos pos : BlockPos.iterate(center.add(-radius, -radius, -radius), center.add(radius, radius, radius))) {
            if (targets.contains(world.getBlockState(pos).getBlock())) {
                count++;
            }
        }
        return count;
    }

    private BlockPos findNearestBlock(ServerWorld world, BlockPos origin, Set<Block> targets, int radius) {
        BlockPos nearest = null;
        double minDistanceSq = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.iterate(origin.add(-radius, -radius, -radius), origin.add(radius, radius, radius))) {
            if (targets.contains(world.getBlockState(pos).getBlock())) {
                double distSq = pos.getSquaredDistance(origin);
                if (distSq < minDistanceSq) {
                    minDistanceSq = distSq;
                    nearest = pos.toImmutable();
                }
            }
        }
        return nearest;
    }

    /**
     * Создает волновой акустический след, идущий ОТ найденного блока руды К игроку.
     */
    private void spawnResonanceTrail(ServerWorld world, Vec3d playerPos, Vec3d orePos) {
        Vec3d vectorToPlayer = playerPos.subtract(orePos);
        double totalDistance = vectorToPlayer.length();
        if (totalDistance < 0.1) return;

        Vec3d dir = vectorToPlayer.normalize();

        // Базис плоскости колец (перпендикуляры к вектору движения)
        Vec3d up = Math.abs(dir.y) < 0.95 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0);
        Vec3d right = dir.crossProduct(up).normalize();
        Vec3d normalUp = right.crossProduct(dir).normalize();

        // 1. Мощная акустическая вспышка прямо на руде
        world.spawnParticles(ParticleTypes.SONIC_BOOM, orePos.x, orePos.y, orePos.z, 1, 0, 0, 0, 0);
        world.spawnParticles(ParticleTypes.GLOW, orePos.x, orePos.y, orePos.z, 12, 0.3, 0.3, 0.3, 0.05);

        // 2. Расходящиеся звуковые волны по направлению к игроку
        // Ставим волны через каждые 1.5 блока по траектории
        double waveInterval = 1.5;
        int waveCount = (int) Math.min(totalDistance / waveInterval, 10);

        DustParticleEffect waveParticle = new DustParticleEffect(new Vector3f(0.25F, 0.95F, 0.90F), 1.75F); // Крупная яркая бирюзовая пыль

        for (int w = 1; w <= waveCount; w++) {
            double currentDist = w * waveInterval;
            Vec3d waveCenter = orePos.add(dir.multiply(currentDist));

            // Радиус кольца увеличивается по мере приближения к игроку (эффект расширяющейся волны)
            double radius = 0.5 + (currentDist / totalDistance) * 1.2;

            // На каждом фронте волны пускаем звуковой хлопок, видимый сквозь стены
            if (w % 2 == 0) {
                world.spawnParticles(ParticleTypes.SONIC_BOOM, waveCenter.x, waveCenter.y, waveCenter.z, 1, 0, 0, 0, 0);
            }

            // Формируем четкое круглое кольцо звука из светящихся частиц
            int pointsInRing = 12;
            for (int i = 0; i < pointsInRing; i++) {
                double angle = (2 * Math.PI / pointsInRing) * i;
                Vec3d ringOffset = right.multiply(Math.cos(angle) * radius)
                        .add(normalUp.multiply(Math.sin(angle) * radius));

                Vec3d ringPoint = waveCenter.add(ringOffset);

                // Светящиеся частицы, которые пробивают темноту пещер
                world.spawnParticles(ParticleTypes.GLOW, ringPoint.x, ringPoint.y, ringPoint.z, 1, 0, 0, 0, 0);
                world.spawnParticles(waveParticle, ringPoint.x, ringPoint.y, ringPoint.z, 1, 0, 0, 0, 0);
            }

            // Осевой направляющий луч (чтобы стрела вектора читалась безошибочно)
            world.spawnParticles(ParticleTypes.END_ROD, waveCenter.x, waveCenter.y, waveCenter.z, 1, 0.02, 0.02, 0.02, 0.01);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains(TARGET_KEY)) {
            Identifier blockId = new Identifier(nbt.getString(TARGET_KEY));
            Block block = Registries.BLOCK.get(blockId);

            block = ResonatorHelper.normalizeToRegularOre(block);

            if (block != Blocks.AIR) {
                tooltip.add(Text.translatable("tooltip.numenology.resonator.tuned", block.getName()).formatted(Formatting.AQUA));
            } else {
                tooltip.add(Text.translatable("tooltip.numenology.resonator.unknown").formatted(Formatting.DARK_RED));
            }
        } else {
            tooltip.add(Text.translatable("tooltip.numenology.resonator.empty").formatted(Formatting.GRAY));
        }

        tooltip.add(Text.translatable("tooltip.numenology.resonator.how_to_calibrate").formatted(Formatting.DARK_GRAY));
        super.appendTooltip(stack, world, tooltip, context);
    }
}