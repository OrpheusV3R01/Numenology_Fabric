package numenology.block.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.Ingredient;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import numenology.block.ModBlockEntities;
import numenology.block.NumenWorldState;
import numenology.block.custom.NumenologistsWorkbenchBlock;
import numenology.energy.NumenChunkData;
import numenology.energy.NumenEnergyManager;
import numenology.item.ModItems;
import numenology.item.custom.NumenAccumulatorItem;
import numenology.recipe.ModRecipes;
import numenology.recipe.NumenologistsWorkbenchRecipe;
import numenology.screen.NumenologistsWorkbenchScreenHandler;

public class NumenologistsWorkbenchBlockEntity extends BlockEntity
        implements Inventory, SidedInventory, NamedScreenHandlerFactory {

    // ===== СЛОТЫ =====
    public static final int GRID_SIZE = 9;
    public static final int SLOT_SOLUTION_NUMEN = 9;
    public static final int SLOT_SOLUTION_UMBRA = 10;
    public static final int SLOT_SOLUTION_LUMEN = 11;
    public static final int SLOT_ACCUMULATOR = 12;
    public static final int SLOT_RESULT = 13;
    public static final int INVENTORY_SIZE = 14;

    // Результат сюда не входит: иначе раздатчик сможет впихнуть предмет
    // в выходной слот, и следующий тик его затрёт.
    private static final int[] ALL_SLOTS = new int[]{
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            SLOT_SOLUTION_NUMEN, SLOT_SOLUTION_UMBRA, SLOT_SOLUTION_LUMEN,
            SLOT_ACCUMULATOR
    };

    public final DefaultedList<ItemStack> inventory =
            DefaultedList.ofSize(INVENTORY_SIZE, ItemStack.EMPTY);

    // ===== СИНХРОНИЗАЦИЯ GUI =====
    private int chunkEnergy = 0;
    private int chunkMaxEnergy = 0;
    private int accumulatorStored = 0;
    private boolean autonomous = false;

    private NumenologistsWorkbenchRecipe cachedRecipe = null;
    private boolean recipeDirty = true;

    public NumenologistsWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NUMENOLOGISTS_WORKBENCH_BE, pos, state);
    }

    // ===== ВИРТУАЛЬНАЯ СЕТКА ДЛЯ ПОИСКА РЕЦЕПТА =====
    private final Inventory craftingView = new Inventory() {

        @Override
        public int size() {
            return GRID_SIZE;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < GRID_SIZE; i++) {
                if (!inventory.get(i).isEmpty()) return false;
            }
            return true;
        }

        @Override
        public ItemStack getStack(int slot) {
            return inventory.get(slot);
        }

        @Override
        public ItemStack removeStack(int slot, int amount) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeStack(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public void setStack(int slot, ItemStack stack) {
        }

        @Override
        public void clear() {
        }

        @Override
        public boolean canPlayerUse(PlayerEntity player) {
            return true;
        }

        @Override
        public boolean isValid(int slot, ItemStack stack) {
            return true;
        }

        @Override
        public void markDirty() {
        }
    };

    // ===== PROPERTY DELEGATE =====

    private final PropertyDelegate propertyDelegate = new PropertyDelegate() {

        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> chunkEnergy;
                case 1 -> chunkMaxEnergy;
                case 2 -> accumulatorStored;
                case 3 -> autonomous ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> chunkEnergy = value;
                case 1 -> chunkMaxEnergy = value;
                case 2 -> accumulatorStored = value;
                case 3 -> autonomous = value != 0;
                default -> {
                }
            }
        }

        @Override
        public int size() {
            return 4;
        }
    };

    public PropertyDelegate getPropertyDelegate() {
        return propertyDelegate;
    }

    // ===== СИНХРОНИЗИРУЕМЫЕ ЗНАЧЕНИЯ =====

    public int getChunkEnergy() {
        return chunkEnergy;
    }

    public int getChunkMaxEnergy() {
        return chunkMaxEnergy;
    }

    public int getAccumulatorStored() {
        return accumulatorStored;
    }

    public boolean isAutonomous() {
        return autonomous;
    }

    public void toggleAutonomous() {
        this.autonomous = !this.autonomous;
        markDirty();
    }

    private void refreshSyncedFields() {
        if (world instanceof ServerWorld serverWorld) {
            NumenChunkData data = NumenEnergyManager.getChunk(serverWorld, new ChunkPos(pos));
            this.chunkEnergy = data.getEnergy();
            this.chunkMaxEnergy = data.getMaxEnergy();
        }
        this.accumulatorStored = readAccumulatorStored();
    }

    private int readAccumulatorStored() {
        ItemStack accumulator = inventory.get(SLOT_ACCUMULATOR);
        if (accumulator.getItem() instanceof NumenAccumulatorItem) {
            return NumenAccumulatorItem.getStored(accumulator);
        }
        return 0;
    }

    // ===== TICK =====

    public static void tick(World world, BlockPos pos, BlockState state,
                            NumenologistsWorkbenchBlockEntity be) {

        if (world.isClient) return;

        be.refreshSyncedFields();
        be.updatePartVisibility(world, pos, state);

        NumenologistsWorkbenchRecipe recipe = be.findRecipe();
        ItemStack result = recipe != null && be.canCraft(recipe)
                ? recipe.getOutput(null).copy()
                : ItemStack.EMPTY;

        ItemStack current = be.inventory.get(SLOT_RESULT);
        if (!ItemStack.areEqual(current, result)) {
            // Результат не сохраняется и не помечается как грязный:
            // он существует только пока открыт артефакторий и оплата возможна.
            be.inventory.set(SLOT_RESULT, result);
        }
    }

    // ===== ВИДИМОСТЬ УСЛОВНЫХ ЧАСТЕЙ МОДЕЛИ =====

    /**
     * Синхронизирует булевы свойства блока с содержимым слотов.
     * Свойства управляют показом колб растворов и накопителя в мультипарт-модели.
     */
    private void updatePartVisibility(World world, BlockPos pos, BlockState state) {
        boolean numen = !inventory.get(SLOT_SOLUTION_NUMEN).isEmpty();
        boolean lumen = !inventory.get(SLOT_SOLUTION_LUMEN).isEmpty();
        boolean umbra = !inventory.get(SLOT_SOLUTION_UMBRA).isEmpty();
        boolean accumulator = !inventory.get(SLOT_ACCUMULATOR).isEmpty();

        BlockState updated = state
                .with(NumenologistsWorkbenchBlock.NUMEN, numen)
                .with(NumenologistsWorkbenchBlock.LUMEN, lumen)
                .with(NumenologistsWorkbenchBlock.UMBRA, umbra)
                .with(NumenologistsWorkbenchBlock.ACCUMULATOR, accumulator);

        // with() возвращает тот же объект, если значения не изменились.
        if (updated != state) {
            world.setBlockState(pos, updated, Block.NOTIFY_LISTENERS);
        }
    }

    // ===== РЕЦЕПТ =====

    private NumenologistsWorkbenchRecipe findRecipe() {
        if (world == null) return null;

        if (recipeDirty) {
            cachedRecipe = world.getRecipeManager()
                    .getFirstMatch(ModRecipes.NUMENOLOGISTS_WORKBENCH_TYPE, craftingView, world)
                    .orElse(null);
            recipeDirty = false;
        }
        return cachedRecipe;
    }

    private void invalidateRecipe() {
        recipeDirty = true;
    }

    // ===== ОПЛАТА =====

    public boolean canCraft() {
        if (world == null || world.isClient) return false;
        refreshSyncedFields();
        NumenologistsWorkbenchRecipe recipe = findRecipe();
        return recipe != null && canCraft(recipe);
    }

    private boolean canCraft(NumenologistsWorkbenchRecipe recipe) {
        return hasSolutions(recipe) && canPay(recipe);
    }

    private boolean hasSolutions(NumenologistsWorkbenchRecipe recipe) {
        return inventory.get(SLOT_SOLUTION_NUMEN).getCount() >= recipe.getSolutionNumen()
                && inventory.get(SLOT_SOLUTION_UMBRA).getCount() >= recipe.getSolutionUmbra()
                && inventory.get(SLOT_SOLUTION_LUMEN).getCount() >= recipe.getSolutionLumen();
    }

    private boolean canPay(NumenologistsWorkbenchRecipe recipe) {
        int cost = recipe.getNumenCost();
        if (cost <= 0) return true;

        if (autonomous) {
            return accumulatorStored >= cost;
        }

        int floor = energyFloor();
        int fromChunk = Math.min(cost, Math.max(0, chunkEnergy - floor));
        int remaining = cost - fromChunk;
        return accumulatorStored >= remaining;
    }

    private int energyFloor() {
        return (chunkMaxEnergy * 2 + 9) / 10;
    }

    // ===== ВЫДАЧА РЕЗУЛЬТАТА =====

    public void onResultTaken(PlayerEntity player) {
        if (world == null || world.isClient) return;

        refreshSyncedFields();

        NumenologistsWorkbenchRecipe recipe = findRecipe();
        if (recipe == null || !canCraft(recipe)) {
            inventory.set(SLOT_RESULT, ItemStack.EMPTY);
            return;
        }

        consumeIngredients(recipe);
        pay(recipe);

        inventory.set(SLOT_RESULT, ItemStack.EMPTY);
        invalidateRecipe();
        markDirty();
    }

    private void consumeIngredients(NumenologistsWorkbenchRecipe recipe) {
        int offsetX = -1;
        int offsetY = -1;

        outer:
        for (int oy = 0; oy <= 3 - recipe.getHeight(); oy++) {
            for (int ox = 0; ox <= 3 - recipe.getWidth(); ox++) {
                if (recipe.matchesAt(craftingView, ox, oy)) {
                    offsetX = ox;
                    offsetY = oy;
                    break outer;
                }
            }
        }

        if (offsetX < 0 || offsetY < 0) return;

        for (int y = 0; y < recipe.getHeight(); y++) {
            for (int x = 0; x < recipe.getWidth(); x++) {
                Ingredient ingredient = recipe.getIngredients().get(x + y * recipe.getWidth());
                if (ingredient.isEmpty()) continue;

                int slot = (x + offsetX) + (y + offsetY) * 3;
                decrementSlot(slot, 1);
            }
        }

        decrementSlot(SLOT_SOLUTION_NUMEN, recipe.getSolutionNumen());
        decrementSlot(SLOT_SOLUTION_UMBRA, recipe.getSolutionUmbra());
        decrementSlot(SLOT_SOLUTION_LUMEN, recipe.getSolutionLumen());
    }

    private void decrementSlot(int slot, int amount) {
        if (amount <= 0) return;

        ItemStack stack = inventory.get(slot);
        if (stack.isEmpty()) return;

        stack.decrement(amount);
        if (stack.isEmpty()) {
            inventory.set(slot, ItemStack.EMPTY);
        }
    }

    private void pay(NumenologistsWorkbenchRecipe recipe) {
        int cost = recipe.getNumenCost();
        if (cost <= 0) return;

        int fromChunk;
        int fromAccumulator;

        if (autonomous) {
            fromChunk = 0;
            fromAccumulator = cost;
        } else {
            int floor = energyFloor();
            fromChunk = Math.min(cost, Math.max(0, chunkEnergy - floor));
            fromAccumulator = cost - fromChunk;
        }

        if (fromChunk > 0 && world instanceof ServerWorld serverWorld) {
            NumenChunkData data = NumenEnergyManager.getChunk(serverWorld, new ChunkPos(pos));
            data.removeEnergy(fromChunk);
            NumenWorldState.get(serverWorld).markDirty();
        }

        if (fromAccumulator > 0) {
            ItemStack accumulator = inventory.get(SLOT_ACCUMULATOR);
            if (accumulator.getItem() instanceof NumenAccumulatorItem) {
                NumenAccumulatorItem.consume(accumulator, fromAccumulator);
            }
        }
    }

    // ===== ВЫБРОС ПРИ РАЗРУШЕНИИ =====

    /** Выбрасывает всё, кроме результата: неоплаченный выход не должен попасть игроку. */
    public void dropContents(World world, BlockPos pos) {
        for (int i = 0; i < SLOT_RESULT; i++) {
            ItemStack stack = inventory.get(i);
            if (!stack.isEmpty()) {
                ItemScatterer.spawn(world, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
                inventory.set(i, ItemStack.EMPTY);
            }
        }
        inventory.set(SLOT_RESULT, ItemStack.EMPTY);
    }

    // ===== NBT =====

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);

        DefaultedList<ItemStack> stored = DefaultedList.ofSize(SLOT_RESULT, ItemStack.EMPTY);
        for (int i = 0; i < SLOT_RESULT; i++) {
            stored.set(i, inventory.get(i));
        }

        Inventories.writeNbt(nbt, stored);
        nbt.putBoolean("Autonomous", autonomous);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);

        DefaultedList<ItemStack> stored = DefaultedList.ofSize(SLOT_RESULT, ItemStack.EMPTY);
        Inventories.readNbt(nbt, stored);

        for (int i = 0; i < SLOT_RESULT; i++) {
            inventory.set(i, stored.get(i));
        }
        inventory.set(SLOT_RESULT, ItemStack.EMPTY);

        autonomous = nbt.getBoolean("Autonomous");
        invalidateRecipe();
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }

    // ===== ЭКРАН =====

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.numenology.numenologists_workbench");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new NumenologistsWorkbenchScreenHandler(syncId, playerInventory, this);
    }

    // ===== INVENTORY =====

    @Override
    public int size() {
        return INVENTORY_SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : inventory) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return inventory.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack result = Inventories.splitStack(inventory, slot, amount);
        if (slot != SLOT_RESULT) invalidateRecipe();
        markDirty();
        return result;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack result = Inventories.removeStack(inventory, slot);
        if (slot != SLOT_RESULT) invalidateRecipe();
        markDirty();
        return result;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        if (slot != SLOT_RESULT) invalidateRecipe();
        markDirty();
    }

    @Override
    public void clear() {
        inventory.clear();
        invalidateRecipe();
        markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        if (slot >= 0 && slot < GRID_SIZE) return true;

        return switch (slot) {
            case SLOT_SOLUTION_NUMEN -> stack.isOf(ModItems.NUMEN_RESIN_SOLUTION);
            case SLOT_SOLUTION_UMBRA -> stack.isOf(ModItems.UMBRA_RESIN_SOLUTION);
            case SLOT_SOLUTION_LUMEN -> stack.isOf(ModItems.LUMEN_RESIN_SOLUTION);
            case SLOT_ACCUMULATOR -> stack.getItem() instanceof NumenAccumulatorItem;
            default -> false;
        };
    }

    // ===== SIDED INVENTORY (ХОППЕРЫ) =====

    @Override
    public int[] getAvailableSlots(Direction side) {
        return ALL_SLOTS;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction direction) {
        return slot >= 0 && slot < SLOT_RESULT && isValid(slot, stack);
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, @Nullable Direction direction) {
        // Извлекать нельзя ничего: иначе хоппер заберёт результат без оплаты.
        return false;
    }
}
