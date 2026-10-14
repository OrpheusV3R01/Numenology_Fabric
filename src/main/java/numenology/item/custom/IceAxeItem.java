package numenology.item.custom;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import numenology.item.ModItems;

public class IceAxeItem extends ToolItem {

    public IceAxeItem(ToolMaterial material, Settings settings) {
        super(material, settings);
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack stack, BlockState state) {
        if (state.isIn(BlockTags.ICE)) {
            return 25.0f;
        }
        if (isOreBlock(state)) {
            return 0.5f;
        }
        if (state.isIn(BlockTags.BASE_STONE_OVERWORLD) || state.isIn(BlockTags.PICKAXE_MINEABLE)) {
            return this.getMaterial().getMiningSpeedMultiplier() * 1.4f;
        }
        return super.getMiningSpeedMultiplier(stack, state);
    }

    @Override
    public boolean isSuitableFor(BlockState state) {
        if (isOreBlock(state)) {
            return false;
        }
        return state.isIn(BlockTags.ICE) || state.isIn(BlockTags.PICKAXE_MINEABLE);
    }

    private boolean isOreBlock(BlockState state) {
        return state.isIn(BlockTags.COAL_ORES)
                || state.isIn(BlockTags.IRON_ORES)
                || state.isIn(BlockTags.COPPER_ORES)
                || state.isIn(BlockTags.GOLD_ORES)
                || state.isIn(BlockTags.REDSTONE_ORES)
                || state.isIn(BlockTags.LAPIS_ORES)
                || state.isIn(BlockTags.DIAMOND_ORES)
                || state.isIn(BlockTags.EMERALD_ORES);
    }

    /**
     * Рейкаст по направлению взгляда перед игроком
     */
    private BlockHitResult getWallHit(World world, PlayerEntity player) {
        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0f);
        Vec3d reachVec = eyePos.add(lookVec.multiply(1.5));

        return world.raycast(new RaycastContext(
                eyePos,
                reachVec,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player
        ));
    }

    private boolean isClimbableBlock(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return !state.isAir() && (state.isOpaque() || state.isIn(BlockTags.ICE) || state.isIn(BlockTags.PICKAXE_MINEABLE));
    }

    /**
     * Зависание на стене (Shift): работает и в основной руке (selected), и во второй (offhand)
     */
    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!(entity instanceof PlayerEntity player)) return;

        // Предмет активен, если выбран в хотбаре (main hand) ИЛИ надет во вторую руку (offhand)
        boolean isHeldInHand = selected || player.getOffHandStack() == stack;

        if (isHeldInHand && player.isSneaking() && !player.isOnGround()) {
            BlockHitResult hit = getWallHit(world, player);

            if (hit.getType() == HitResult.Type.BLOCK && isClimbableBlock(world, hit.getBlockPos())) {
                Vec3d vel = player.getVelocity();

                // Фиксируем по вертикали
                if (vel.y < 0.0) {
                    player.setVelocity(vel.x * 0.4, 0.0, vel.z * 0.4);
                    player.velocityModified = true;
                    player.fallDistance = 0.0f;
                }
            }
        }
        super.inventoryTick(stack, world, entity, slot, selected);
    }

    /**
     * Срабатывает с любой руки при клике ПКМ по блоку
     */
    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (player == null) return ActionResult.PASS;

        // Убрали проверку на Hand.OFF_HAND — теперь работает с любой руки
        if (player.isSneaking()) {
            World world = context.getWorld();
            BlockPos clickedPos = context.getBlockPos();

            if (isClimbableBlock(world, clickedPos)) {
                performClimb(world, player, context.getHand(), context.getStack(), clickedPos);
                return ActionResult.success(world.isClient);
            }
        }
        return super.useOnBlock(context);
    }

    /**
     * Срабатывает с любой руки при клике ПКМ в воздух перед стеной
     */
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        // Убрали проверку на Hand.OFF_HAND
        if (user.isSneaking()) {
            BlockHitResult hit = getWallHit(world, user);

            if (hit.getType() == HitResult.Type.BLOCK && isClimbableBlock(world, hit.getBlockPos())) {
                performClimb(world, user, hand, stack, hit.getBlockPos());
                return TypedActionResult.success(stack, world.isClient);
            }
        }
        return super.use(world, user, hand);
    }

    /**
     * Логика подтягивания
     */
    private void performClimb(World world, PlayerEntity player, Hand hand, ItemStack stack, BlockPos wallPos) {
        Vec3d vel = player.getVelocity();

        player.setVelocity(vel.x * 0.1, 0.48, vel.z * 0.1);
        player.velocityModified = true;
        player.fallDistance = 0.0f;

        if (!world.isClient) {
            stack.damage(1, player, p -> p.sendToolBreakStatus(hand));

            if (world instanceof ServerWorld serverWorld) {
                BlockState state = world.getBlockState(wallPos);
                serverWorld.spawnParticles(
                        new BlockStateParticleEffect(ParticleTypes.BLOCK, state),
                        player.getX(),
                        player.getY() + 1.0,
                        player.getZ(),
                        8, 0.15, 0.15, 0.15, 0.05
                );
            }
        }

        world.playSound(
                player,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ITEM_SHIELD_BLOCK,
                SoundCategory.PLAYERS,
                0.7f,
                1.5f
        );
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        return ingredient.isOf(ModItems.HARDENED_IRON_INGOT) || super.canRepair(stack, ingredient);
    }

    @Override
    public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!world.isClient && state.getHardness(world, pos) != 0.0f) {
            stack.damage(1, miner, e -> e.sendEquipmentBreakStatus(EquipmentSlot.MAINHAND));
        }
        return true;
    }
}