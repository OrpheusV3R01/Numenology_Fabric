package numenology.item.custom;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeveledCauldronBlock;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Pair;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import numenology.client.render.RadiatorBackpackGeoRenderer;
import numenology.item.ModItems;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.RenderProvider;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class RadiatorBackpackItem extends TrinketItem implements GeoItem {
    public static final String WATER_KEY = "WaterLevel";
    public static final int MAX_WATER = 1000; // Хватит на ~500 тиков огня или 250 тиков лавы

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Supplier<Object> renderProvider = GeoItem.makeRenderer(this);

    public RadiatorBackpackItem(Settings settings) {
        super(settings);
    }

    /* === NBT И ЛОГИКА ВОДЫ === */

    public static int getWater(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null ? nbt.getInt(WATER_KEY) : 0;
    }

    public static void setWater(ItemStack stack, int amount) {
        stack.getOrCreateNbt().putInt(WATER_KEY, MathHelper.clamp(amount, 0, MAX_WATER));
    }

    public static boolean addWater(ItemStack stack, int amount) {
        int current = getWater(stack);
        if (current >= MAX_WATER) return false;
        setWater(stack, current + amount);
        return true;
    }

    public static boolean consumeWater(ItemStack stack, int amount) {
        int current = getWater(stack);
        if (current >= amount) {
            setWater(stack, current - amount);
            return true;
        }
        return false;
    }

    /* === ВИЗУАЛИЗАЦИЯ ПОЛОСКИ ЗАПРАВКИ (DURABILITY BAR) === */

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return getWater(stack) < MAX_WATER; // Показываем полоску, если ранец не полон
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return Math.round((float) getWater(stack) * 13.0F / (float) MAX_WATER);
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        // Чистый голубой цвет воды (RGB 0x3F76E4)
        return 0x3F76E4;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        int water = getWater(stack);
        tooltip.add(Text.translatable("tooltip.numenology.radiator_backpack.water", water, MAX_WATER)
                .formatted(Formatting.AQUA));
        super.appendTooltip(stack, world, tooltip, context);
    }

    /* === ЗАПРАВКА ЧЕРЕЗ ПКМ (ПО БЛОКУ ИЛИ ИЗ РУКИ) === */

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        PlayerEntity player = context.getPlayer();
        ItemStack stack = context.getStack();
        BlockState state = world.getBlockState(pos);

        // Заправка из ванильного котла с водой
        if (state.isOf(Blocks.WATER_CAULDRON)) {
            if (getWater(stack) < MAX_WATER) {
                if (!world.isClient) {
                    addWater(stack, 333); // 1 уровень котла = треть бака
                    LeveledCauldronBlock.decrementFluidLevel(state, world, pos);
                    world.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
                return ActionResult.success(world.isClient);
            }
        }
        return super.useOnBlock(context);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        // Рейкаст на поиск источника воды в мире при клике ранцем в руке
        BlockHitResult hitResult = raycast(world, user, RaycastContext.FluidHandling.SOURCE_ONLY);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hitResult.getBlockPos();
            if (world.getFluidState(pos).isOf(Fluids.WATER)) {
                if (addWater(stack, MAX_WATER)) {
                    world.playSound(user, user.getX(), user.getY(), user.getZ(),
                            SoundEvents.ITEM_BUCKET_FILL, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    return TypedActionResult.success(stack, world.isClient());
                }
            }
        }

        return super.use(world, user, hand);
    }

    /* === ПОГЛОЩЕНИЕ УРОНА === */

    public static boolean tryAbsorbHeatDamage(LivingEntity entity, DamageSource source, float amount) {
        boolean isHeatDamage = source.isOf(DamageTypes.IN_FIRE)
                || source.isOf(DamageTypes.ON_FIRE)
                || source.isOf(DamageTypes.LAVA)
                || source.isOf(DamageTypes.HOT_FLOOR);

        if (!isHeatDamage) return false;

        Optional<Pair<SlotReference, ItemStack>> trinketData = TrinketsApi.getTrinketComponent(entity)
                .flatMap(comp -> comp.getEquipped(ModItems.RADIATOR_BACKPACK).stream().findFirst());

        if (trinketData.isEmpty()) return false;

        ItemStack backpackStack = trinketData.get().getRight();

        // Расход воды: 2 за огонь, 5 за лаву
        int waterCost = source.isOf(DamageTypes.LAVA) ? 5 : 2;

        // Если воды недостаточно — защита не срабатывает, игрок начинает получать урон
        if (!consumeWater(backpackStack, waterCost)) {
            return false;
        }

        // Пар и шипение при активном охлаждении
        if (!entity.getWorld().isClient && entity.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    entity.getX(),
                    entity.getY() + 1.1,
                    entity.getZ(),
                    2,
                    0.15, 0.15, 0.15,
                    0.03
            );

            if (entity.getRandom().nextFloat() < 0.25F) { // Звук шипения с небольшим шансом, чтобы не спамить
                serverWorld.playSound(
                        null,
                        entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.BLOCK_FIRE_EXTINGUISH,
                        SoundCategory.PLAYERS,
                        0.35F,
                        1.2F + (entity.getRandom().nextFloat() * 0.3F)
                );
            }
        }

        entity.extinguish();
        return true;
    }

    /* === GECKOLIB & TRINKETS === */

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public Supplier<Object> getRenderProvider() {
        return this.renderProvider;
    }

    @Override
    public void createRenderer(Consumer<Object> consumer) {
        consumer.accept(new RenderProvider() {
            private RadiatorBackpackGeoRenderer renderer;

            @Override
            public BuiltinModelItemRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new RadiatorBackpackGeoRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        String group = slot.inventory().getSlotType().getGroup();
        String name = slot.inventory().getSlotType().getName();
        return group.equals("chest") && (name.equals("back") || name.equals("cape"));
    }
}