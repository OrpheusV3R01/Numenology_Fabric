package numenology.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.ArrayPropertyDelegate;

import numenology.block.entity.DryingTableBlockEntity;

public class DryingTableScreenHandler extends ScreenHandler {

    private final PropertyDelegate propertyDelegate;
    private final DryingTableBlockEntity blockEntity;

    public DryingTableScreenHandler(int syncId, PlayerInventory playerInventory, DryingTableBlockEntity blockEntity) {
        super(ModScreenHandlers.DRYING_TABLE, syncId);

        this.blockEntity = blockEntity;
        this.propertyDelegate = blockEntity.getPropertyDelegate();

        // Координаты для сетки 2x2
        int[] inputXs = {9, 96, 9, 96};
        int[] inputYs = {17, 17, 43, 43};

        int[] outputXs = {61, 148, 61, 148};
        int[] outputYs = {17, 17, 43, 43};

        // ===== ВХОДНЫЕ СЛОТЫ (0 - 3) =====
        for (int i = 0; i < 4; i++) {
            final int index = i;
            this.addSlot(new Slot(blockEntity, index, inputXs[index], inputYs[index]) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return blockEntity.getStack(index + 4).isEmpty();
                }
                @Override
                public int getMaxItemCount() {
                    return 1; // Ограничение в 1 предмет сохранено
                }
            });
        }

        // ===== ВЫХОДНЫЕ СЛОТЫ (4 - 7) =====
        for (int i = 0; i < 4; i++) {
            this.addSlot(new Slot(blockEntity, i + 4, outputXs[i], outputYs[i]) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return false;
                }
            });
        }

        // ===== ИНВЕНТАРЬ ИГРОКА =====
        for (int m = 0; m < 3; ++m) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + m * 9 + 9, 8 + l * 18, 84 + m * 18));
            }
        }

        // ===== ХОТБАР =====
        for (int m = 0; m < 9; ++m) {
            this.addSlot(new Slot(playerInventory, m, 8 + m * 18, 142));
        }

        this.addProperties(this.propertyDelegate);
    }

    public DryingTableScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new DryingTableBlockEntity(
                net.minecraft.util.math.BlockPos.ORIGIN,
                net.minecraft.block.Blocks.AIR.getDefaultState()
        ));
    }

    @Override
    public boolean canUse(PlayerEntity player) { return true; }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        // Здесь потребуется логика Shift-клика для 8 слотов (если она вам нужна)
        return ItemStack.EMPTY;
    }

    // Методы для получения прогресса конкретного слота
    public int getProgress(int slotId) {
        return this.propertyDelegate.get(slotId);
    }

    public int getMaxProgress(int slotId) {
        return this.propertyDelegate.get(slotId + 4);
    }
}