package numenology.screen;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import numenology.block.entity.NumenologistsWorkbenchBlockEntity;
import numenology.item.ModItems;
import numenology.item.custom.NumenAccumulatorItem;

public class NumenologistsWorkbenchScreenHandler extends ScreenHandler {

    // ===== ГЕОМЕТРИЯ GUI =====
    public static final int BACKGROUND_WIDTH = 176;
    public static final int BACKGROUND_HEIGHT = 208;

    public static final int GRID_X = 63;
    public static final int GRID_Y = 39;

    // Растворы идут горизонтально по верхнему краю панели.
    public static final int SOLUTION_Y = 15;
    public static final int SOLUTION_NUMEN_X = 58;
    public static final int SOLUTION_UMBRA_X = 81;
    public static final int SOLUTION_LUMEN_X = 104;

    public static final int ACCUMULATOR_X = 21;
    public static final int ACCUMULATOR_Y = 39;

    public static final int RESULT_X = 134;
    public static final int RESULT_Y = 57;

    public static final int PLAYER_INV_X = 8;
    public static final int PLAYER_INV_Y = 126;
    public static final int HOTBAR_Y = 184;

    public static final int PLAYER_INV_START = NumenologistsWorkbenchBlockEntity.INVENTORY_SIZE;

    private final NumenologistsWorkbenchBlockEntity blockEntity;
    private final PropertyDelegate propertyDelegate;

    // ===== ОСНОВНОЙ КОНСТРУКТОР =====
    public NumenologistsWorkbenchScreenHandler(int syncId, PlayerInventory playerInventory,
                                               NumenologistsWorkbenchBlockEntity blockEntity) {
        super(ModScreenHandlers.NUMENOLOGISTS_WORKBENCH, syncId);

        this.blockEntity = blockEntity;
        this.propertyDelegate = blockEntity.getPropertyDelegate();

        // Сетка 3×3
        for (int i = 0; i < NumenologistsWorkbenchBlockEntity.GRID_SIZE; i++) {
            this.addSlot(new Slot(blockEntity, i,
                    GRID_X + (i % 3) * 18,
                    GRID_Y + (i / 3) * 18));
        }

        // Растворы смол: по одному слоту на тип
        this.addSlot(new Slot(blockEntity, NumenologistsWorkbenchBlockEntity.SLOT_SOLUTION_NUMEN,
                SOLUTION_NUMEN_X, SOLUTION_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(ModItems.NUMEN_RESIN_SOLUTION);
            }
        });

        this.addSlot(new Slot(blockEntity, NumenologistsWorkbenchBlockEntity.SLOT_SOLUTION_UMBRA,
                SOLUTION_UMBRA_X, SOLUTION_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(ModItems.UMBRA_RESIN_SOLUTION);
            }
        });

        this.addSlot(new Slot(blockEntity, NumenologistsWorkbenchBlockEntity.SLOT_SOLUTION_LUMEN,
                SOLUTION_LUMEN_X, SOLUTION_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(ModItems.LUMEN_RESIN_SOLUTION);
            }
        });

        // Накопитель
        this.addSlot(new Slot(blockEntity, NumenologistsWorkbenchBlockEntity.SLOT_ACCUMULATOR,
                ACCUMULATOR_X, ACCUMULATOR_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.getItem() instanceof NumenAccumulatorItem;
            }

            @Override
            public int getMaxItemCount() {
                return 1;
            }
        });

        // Результат: только вывод
        this.addSlot(new Slot(blockEntity, NumenologistsWorkbenchBlockEntity.SLOT_RESULT,
                RESULT_X, RESULT_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return false;
            }

            @Override
            public boolean canTakeItems(PlayerEntity player) {
                if (getStack().isEmpty()) return false;

                World world = blockEntity.getWorld();
                if (world == null || world.isClient) {
                    return true;
                }
                return blockEntity.canCraft();
            }

            @Override
            public void onTakeItem(PlayerEntity player, ItemStack stack) {
                super.onTakeItem(player, stack);
                blockEntity.onResultTaken(player);
            }
        });

        // Инвентарь игрока: 3 ряда
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory,
                        col + row * 9 + 9,
                        PLAYER_INV_X + col * 18,
                        PLAYER_INV_Y + row * 18));
            }
        }

        // Хотбар
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col,
                    PLAYER_INV_X + col * 18, HOTBAR_Y));
        }

        this.addProperties(this.propertyDelegate);
    }

    // ===== КЛИЕНТСКИЙ FALLBACK =====
    public NumenologistsWorkbenchScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new NumenologistsWorkbenchBlockEntity(
                BlockPos.ORIGIN,
                Blocks.AIR.getDefaultState()
        ));
    }

    // ===== ПРОВЕРКИ =====

    @Override
    public boolean canUse(PlayerEntity player) {
        World world = blockEntity.getWorld();
        if (world == null) return true;

        return world.getBlockEntity(blockEntity.getPos()) == blockEntity
                && player.squaredDistanceTo(
                blockEntity.getPos().getX() + 0.5,
                blockEntity.getPos().getY() + 0.5,
                blockEntity.getPos().getZ() + 0.5
        ) <= 64.0;
    }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        if (id == 0) {
            blockEntity.toggleAutonomous();
            return true;
        }
        return false;
    }

    // ===== SHIFT-КЛИК =====

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();

        int playerStart = PLAYER_INV_START;
        int playerEnd = this.slots.size();

        if (index == NumenologistsWorkbenchBlockEntity.SLOT_RESULT) {
            // Результат переносим только целиком: иначе частичный перенос
            // спишет ингредиенты за предметы, которых игрок не получил.
            if (countInsertableSpace(stack, playerStart, playerEnd) < stack.getCount()) {
                return ItemStack.EMPTY;
            }
            if (!this.insertItem(stack, playerStart, playerEnd, true)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }

            // Обязательно: списание ингредиентов и энергии происходит только здесь.
            slot.onTakeItem(player, original);
            return original;
        }

        if (index < NumenologistsWorkbenchBlockEntity.INVENTORY_SIZE) {
            if (!this.insertItem(stack, playerStart, playerEnd, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.insertItem(stack, 0, NumenologistsWorkbenchBlockEntity.SLOT_RESULT, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }

        return original;
    }

    /** Сколько предметов из стака поместится в указанном диапазоне слотов. */
    private int countInsertableSpace(ItemStack stack, int start, int end) {
        int space = 0;

        for (int i = start; i < end; i++) {
            Slot slot = this.slots.get(i);
            ItemStack target = slot.getStack();

            int limit = Math.min(slot.getMaxItemCount(), stack.getMaxCount());

            if (target.isEmpty()) {
                space += limit;
            } else if (ItemStack.canCombine(target, stack)) {
                space += Math.max(0, limit - target.getCount());
            }
        }

        return space;
    }

    // ===== ДЛЯ ЭКРАНА =====

    public int getChunkEnergy() {
        return this.propertyDelegate.get(0);
    }

    public int getChunkMaxEnergy() {
        return this.propertyDelegate.get(1);
    }

    public int getAccumulatorStored() {
        return this.propertyDelegate.get(2);
    }

    public boolean isAutonomous() {
        return this.propertyDelegate.get(3) != 0;
    }
}
