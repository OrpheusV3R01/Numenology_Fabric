package numenology.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import numenology.block.ModBlockEntities;
import numenology.block.custom.FermentationBarrelBlock;
import numenology.recipe.FermentationRecipe;
import numenology.recipe.FermentationRecipeManager;
import org.jetbrains.annotations.Nullable;

public class FermentationBarrelBlockEntity extends BlockEntity {

    private boolean isFermenting = false;
    private int progress = 0;
    private int maxProgress = 3600;
    private boolean hasSugarBoost = false;

    private ItemStack inputStack = ItemStack.EMPTY;
    private ItemStack catalystStack = ItemStack.EMPTY;
    private ItemStack resultStack = ItemStack.EMPTY;

    public FermentationBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTATION_BARREL_BE, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, FermentationBarrelBlockEntity entity) {
        if (world.isClient) return;

        if (entity.isFermenting) {
            entity.progress++;

            if (entity.progress % 100 == 0 && world.random.nextFloat() < 0.3f) {
                world.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.4f, 0.8f);
            }

            if (entity.progress >= entity.maxProgress) {
                entity.finishFermentation(world, pos, state);
            }
        }
    }

    private void finishFermentation(World world, BlockPos pos, BlockState state) {
        this.isFermenting = false;
        this.progress = 0;
        this.hasSugarBoost = false;

        // Поиск рецепта в JSON менеджере
        FermentationRecipe recipe = FermentationRecipeManager.getRecipe(this.inputStack, this.catalystStack);

        if (recipe != null) {
            this.resultStack = recipe.result.copy();
        }

        this.inputStack = ItemStack.EMPTY;
        this.catalystStack = ItemStack.EMPTY;

        world.setBlockState(pos, state.with(FermentationBarrelBlock.READY, true), 3);
        world.playSound(null, pos, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.8f, 1.2f);
        this.markDirty();
    }

    public boolean insertJuice(ItemStack juice) {
        if (!isFermenting && inputStack.isEmpty() && resultStack.isEmpty()) {
            // Ищем любой рецепт (с катализатором или без), подходящий под этот сок
            FermentationRecipe recipe = FermentationRecipeManager.getRecipeForJuice(juice);
            if (recipe == null) return false;

            this.inputStack = juice.copy();
            this.inputStack.setCount(1);
            this.isFermenting = true;
            this.progress = 0;
            this.hasSugarBoost = false;
            this.maxProgress = recipe.time;

            this.markDirty();
            return true;
        }
        return false;
    }

    public ItemStack getResultStack() { return this.resultStack; }

    public boolean insertCatalyst(ItemStack catalyst) {
        if (isFermenting && catalystStack.isEmpty()) {
            // Проверяем, есть ли валидный рецепт для текущего сока с данным катализатором
            FermentationRecipe recipe = FermentationRecipeManager.getRecipe(this.inputStack, catalyst);
            if (recipe == null) return false;

            this.catalystStack = catalyst.copy();
            this.catalystStack.setCount(1);
            this.maxProgress = recipe.time; // Переназначаем время из рецепта

            this.markDirty();
            return true;
        }
        return false;
    }

    public boolean applySugarBoost() {
        if (isFermenting && !hasSugarBoost && catalystStack.isEmpty()) {
            int remainingTicks = this.maxProgress - this.progress;
            if (remainingTicks > 0) {
                int cutAmount = (int) (remainingTicks * 0.20f);
                this.progress += cutAmount;
                this.hasSugarBoost = true;
                this.markDirty();
                return true;
            }
        }
        return false;
    }

    public boolean isReady() { return !resultStack.isEmpty(); }
    public boolean isFermenting() { return isFermenting; }

    public ItemStack extractResult() {
        if (isReady()) {
            ItemStack output = this.resultStack.copy();
            this.resultStack = ItemStack.EMPTY;
            this.markDirty();
            return output;
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("IsFermenting", isFermenting);
        nbt.putBoolean("HasSugarBoost", hasSugarBoost);
        nbt.putInt("Progress", progress);
        nbt.putInt("MaxProgress", maxProgress);

        if (!inputStack.isEmpty()) nbt.put("InputStack", inputStack.writeNbt(new NbtCompound()));
        if (!catalystStack.isEmpty()) nbt.put("CatalystStack", catalystStack.writeNbt(new NbtCompound()));
        if (!resultStack.isEmpty()) nbt.put("ResultStack", resultStack.writeNbt(new NbtCompound()));
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        isFermenting = nbt.getBoolean("IsFermenting");
        hasSugarBoost = nbt.getBoolean("HasSugarBoost");
        progress = nbt.getInt("Progress");
        maxProgress = nbt.getInt("MaxProgress");

        inputStack = nbt.contains("InputStack") ? ItemStack.fromNbt(nbt.getCompound("InputStack")) : ItemStack.EMPTY;
        catalystStack = nbt.contains("CatalystStack") ? ItemStack.fromNbt(nbt.getCompound("CatalystStack")) : ItemStack.EMPTY;
        resultStack = nbt.contains("ResultStack") ? ItemStack.fromNbt(nbt.getCompound("ResultStack")) : ItemStack.EMPTY;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket toUpdatePacket() { return BlockEntityUpdateS2CPacket.create(this); }

    @Override
    public NbtCompound toInitialChunkDataNbt() { return createNbt(); }
}