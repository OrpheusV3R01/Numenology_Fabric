package numenology.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import numenology.block.ModBlockEntities;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.object.PlayState;

public class MagneticMixerBlockEntity extends BlockEntity implements GeoBlockEntity, Inventory {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(2, ItemStack.EMPTY);

    // --- ПЕРЕМЕННЫЕ ПРОЦЕССА ---
    public boolean isActive = false;
    public int progress = 0;
    public int maxProgress = 100; // 100 тиков = 5 секунд (базовое значение, перезаписывается из рецепта)

    private static final RawAnimation SPIN_ANIM = RawAnimation.begin().thenLoop("animation.magnetic_mixer.spin");

    public MagneticMixerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MAGNETIC_MIXER_BE, pos, state);
    }

    // --- ЛОГИКА ТАЙМЕРА (TICK) ---
    public static void tick(World world, BlockPos pos, BlockState state, MagneticMixerBlockEntity entity) {
        if (world.isClient) return;

        if (entity.isActive) {
            entity.progress++;

            if (entity.progress >= entity.maxProgress) {
                entity.craft(world, pos); // Пытаемся завершить крафт
            }
        }
    }

    public boolean startCrafting() {
        if (!this.isActive && !this.getStack(0).isEmpty() && !this.getStack(1).isEmpty()) {

            // Обращаемся напрямую к нашему менеджеру
            numenology.recipe.MagneticMixerRecipe recipe = numenology.recipe.MagneticMixerRecipeManager.getRecipe(this.getStack(0), this.getStack(1));

            if (recipe == null) return false;

            this.isActive = true;
            this.progress = 0;
            this.maxProgress = recipe.time;
            this.markDirty();

            if (this.world != null) {
                triggerAnim("controller", "spin");
                this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), 3);
            }
            return true;
        }
        return false;
    }

    private void craft(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos) {
        this.isActive = false;
        this.progress = 0;
        this.markDirty();
        world.updateListeners(pos, this.getCachedState(), this.getCachedState(), 3);

        numenology.recipe.MagneticMixerRecipe recipe = numenology.recipe.MagneticMixerRecipeManager.getRecipe(this.getStack(0), this.getStack(1));
        if (recipe == null) return;

        boolean hasEnergyToCraft = false;

        if (world instanceof net.minecraft.server.world.ServerWorld serverWorld) {
            net.minecraft.util.math.ChunkPos chunkPos = new net.minecraft.util.math.ChunkPos(pos);
            numenology.energy.NumenChunkData chunkData = numenology.energy.NumenEnergyManager.getChunk(serverWorld, chunkPos);

            // Статичное списание энергии в 5 единиц
            if (chunkData != null && chunkData.getEnergy() >= 5) {
                chunkData.removeEnergy(5);
                if (world.random.nextBoolean()) {
                    chunkData.addMiasma(1);
                }
                numenology.block.NumenWorldState.get(serverWorld).markDirty();
                hasEnergyToCraft = true;
            }
        }

        if (hasEnergyToCraft) {
            this.removeStack(1, 1);
            this.setStack(0, recipe.result.copy());
            world.playSound(null, pos, net.minecraft.sound.SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 1.2f);
        } else {
            world.playSound(null, pos, net.minecraft.sound.SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE, net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 1.0f);
        }
    }


    // --- GECKOLIB АНИМАЦИИ ---
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> {
            if (this.isActive) {
                return state.setAndContinue(SPIN_ANIM);
            }
            // Правильный способ остановить анимацию в GeckoLib 4
            return PlayState.STOP;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    // --- СОХРАНЕНИЕ ---
    @Override
    public void markDirty() {
        super.markDirty();
        if (this.world != null && !this.world.isClient) {
            this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), 3);
        }
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket toUpdatePacket() { return BlockEntityUpdateS2CPacket.create(this); }

    @Override
    public NbtCompound toInitialChunkDataNbt() { return createNbt(); }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, this.inventory);
        nbt.putBoolean("IsActive", this.isActive);
        nbt.putInt("Progress", this.progress);
        nbt.putInt("MaxProgress", this.maxProgress);
    }


    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.inventory.clear();
        Inventories.readNbt(nbt, this.inventory);
        this.isActive = nbt.getBoolean("IsActive");
        this.progress = nbt.getInt("Progress");
        // Без этого незавершённый крафт после перезагрузки чанка
        // досчитывался за дефолтные 100 тиков вместо recipe.time.
        this.maxProgress = nbt.contains("MaxProgress") ? Math.max(1, nbt.getInt("MaxProgress")) : 100;
    }

    // --- ИНВЕНТАРЬ ---
    @Override
    public int size() { return inventory.size(); }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.inventory) return stack.isEmpty();
        return true;
    }

    @Override
    public ItemStack getStack(int slot) { return inventory.get(slot); }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack result = Inventories.splitStack(this.inventory, slot, amount);
        if (!result.isEmpty()) this.markDirty();
        return result;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack result = Inventories.removeStack(this.inventory, slot);
        this.markDirty();
        return result;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        this.inventory.set(slot, stack);
        if (stack.getCount() > this.getMaxCountPerStack()) stack.setCount(this.getMaxCountPerStack());
        this.markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) { return true; }

    @Override
    public void clear() {
        this.inventory.clear();
        this.markDirty();
    }
}