package numenology.block.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import numenology.block.ModBlockEntities;
import numenology.recipe.DryingTableRecipe;
import numenology.recipe.ModRecipes;
import org.jetbrains.annotations.Nullable;

public class DryingTableBlockEntity extends BlockEntity implements Inventory, NamedScreenHandlerFactory {

    // 8 слотов: 0-3 (Вход), 4-7 (Выход)
    public final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(8, ItemStack.EMPTY);

    // Массивы для 4 независимых процессов
    private final int[] progress = new int[4];
    private final int[] maxProgress = new int[4];
    private final int[] idleTime = new int[4];

    private static final int BURN_TO_ASH_TIME = 9600;

    // PropertyDelegate теперь передает 8 значений (4 текущих прогресса + 4 максимальных)
    private final PropertyDelegate propertyDelegate = new PropertyDelegate() {
        @Override
        public int get(int index) {
            if (index < 4) return progress[index];
            if (index < 8) return maxProgress[index - 4];
            return 0;
        }

        @Override
        public void set(int index, int value) {
            if (index < 4) progress[index] = value;
            else if (index < 8) maxProgress[index - 4] = value;
        }

        @Override
        public int size() { return 8; }
    };

    public DryingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRYING_TABLE_BE, pos, state);
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, inventory);
        nbt.putIntArray("Progresses", progress);
        nbt.putIntArray("MaxProgresses", maxProgress);
        nbt.putIntArray("IdleTimes", idleTime);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.inventory.clear();
        Inventories.readNbt(nbt, inventory);

        // Безопасное чтение массивов
        int[] loadedProgress = nbt.getIntArray("Progresses");
        int[] loadedMax = nbt.getIntArray("MaxProgresses");
        int[] loadedIdle = nbt.getIntArray("IdleTimes");

        for (int i = 0; i < 4; i++) {
            progress[i] = loadedProgress.length > i ? loadedProgress[i] : 0;
            maxProgress[i] = loadedMax.length > i ? loadedMax[i] : 0;
            idleTime[i] = loadedIdle.length > i ? loadedIdle[i] : 0;
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, DryingTableBlockEntity be) {
        if (world.isClient) return;

        boolean isDirty = false;

        for (int i = 0; i < 4; i++) {
            int inSlot = i;
            int outSlot = i + 4;

            ItemStack inputStack = be.inventory.get(inSlot);

            if (inputStack.isEmpty()) {
                if (be.progress[i] != 0 || be.maxProgress[i] != 0 || be.idleTime[i] != 0) {
                    be.progress[i] = 0;
                    be.maxProgress[i] = 0;
                    be.idleTime[i] = 0;
                    isDirty = true;
                }
                continue;
            }

            DryingTableRecipe recipe = be.getCurrentRecipe(world, inSlot);

            if (recipe != null) {
                be.idleTime[i] = 0;

                if (be.maxProgress[i] != recipe.getDryingTime()) {
                    be.maxProgress[i] = recipe.getDryingTime();
                    be.progress[i] = 0;
                }

                be.progress[i]++;

                // Частицы дыма (можно слегка смещать координаты в зависимости от слота `i`)
                if (be.progress[i] % 20 == 0) {
                    world.addParticle(
                            ParticleTypes.SMOKE,
                            pos.getX() + 0.3 + (i % 2) * 0.4, pos.getY() + 1.2, pos.getZ() + 0.3 + (i / 2) * 0.4,
                            0, 0.05, 0
                    );
                }

                if (be.progress[i] >= be.maxProgress[i]) {
                    be.craftRecipe(world, pos, recipe, inSlot, outSlot);
                    be.progress[i] = 0;
                }
                isDirty = true;
            } else {
                be.progress[i] = 0;
                be.maxProgress[i] = 0;
                be.idleTime[i]++;

                if (be.idleTime[i] >= BURN_TO_ASH_TIME) {
                    be.inventory.set(inSlot, ItemStack.EMPTY);
                    be.idleTime[i] = 0;

                    ItemStack ash = new ItemStack(
                            net.minecraft.registry.Registries.ITEM.get(
                                    new net.minecraft.util.Identifier("numenology", "ash")
                            )
                    );

                    if (!ash.isEmpty()) {
                        dropStack(world, pos, ash);
                    }
                    isDirty = true;
                }
            }
        }

        if (isDirty) be.markDirty();
    }

    private DryingTableRecipe getCurrentRecipe(World world, int inSlot) {
        SimpleInventory inv = new SimpleInventory(1);
        inv.setStack(0, this.inventory.get(inSlot));
        return world.getRecipeManager()
                .getFirstMatch(ModRecipes.DRYING_TABLE_TYPE, inv, world)
                .orElse(null);
    }

    private void craftRecipe(World world, BlockPos pos, DryingTableRecipe recipe, int inSlot, int outSlot) {
        this.inventory.get(inSlot).decrement(recipe.getCount());
        ItemStack result = recipe.getOutput(null).copy();

        ItemStack outputStack = this.inventory.get(outSlot);
        if (outputStack.isEmpty()) {
            this.inventory.set(outSlot, result);
        } else if (outputStack.isOf(result.getItem()) &&
                outputStack.getCount() + result.getCount() <= outputStack.getMaxCount()) {
            outputStack.increment(result.getCount());
        } else {
            dropStack(world, pos, result);
        }
    }

    private static void dropStack(World world, BlockPos pos, ItemStack stack) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5;
        ItemEntity entity = new ItemEntity(world, x, y, z, stack);
        entity.setVelocity(0, 0.1, 0);
        world.spawnEntity(entity);
    }

    public PropertyDelegate getPropertyDelegate() { return propertyDelegate; }

    @Override
    public Text getDisplayName() { return Text.translatable("block.numenology.drying_table"); }

    @Override
    public NbtCompound toInitialChunkDataNbt() { return createNbt(); }

    @Override
    public net.minecraft.screen.ScreenHandler createMenu(int syncId, net.minecraft.entity.player.PlayerInventory playerInventory, net.minecraft.entity.player.PlayerEntity player) {
        return new numenology.screen.DryingTableScreenHandler(syncId, playerInventory, this);
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public void markDirty() {
        super.markDirty();
        if (this.world != null && !this.world.isClient) {
            this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() {
        for (ItemStack s : inventory) if (!s.isEmpty()) return false;
        return true;
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        // Слоты 4-7 (Выход): воронки не могут ничего положить
        if (slot >= 4) return false;

        // Слоты 0-3 (Вход): проверяем соответствующий слот выхода (slot + 4) и сам входной слот
        return this.getStack(slot + 4).isEmpty() && this.getStack(slot).isEmpty();
    }

    @Override public ItemStack getStack(int slot) { return inventory.get(slot); }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack result = Inventories.splitStack(inventory, slot, amount);
        if (!result.isEmpty()) markDirty();
        return result;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack result = Inventories.removeStack(inventory, slot);
        if (!result.isEmpty()) markDirty();
        return result;
    }

    @Override public void setStack(int slot, ItemStack stack) { inventory.set(slot, stack); markDirty(); }
    @Override public void clear() { inventory.clear(); }
    @Override public boolean canPlayerUse(net.minecraft.entity.player.PlayerEntity player) { return true; }
}