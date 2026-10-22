package numenology.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

import numenology.block.entity.ResearchTableBlockEntity;

public class ResearchTableScreenHandler extends ScreenHandler {

    private final Inventory inventory;
    private final BlockPos blockPos;

    public ResearchTableScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(3), null);
    }

    public ResearchTableScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory) {
        this(syncId, playerInventory, inventory, null);
    }

    public ResearchTableScreenHandler(int syncId, PlayerInventory playerInventory, ResearchTableBlockEntity table) {
        this(syncId, playerInventory, table, table.getPos());
    }

    public ResearchTableScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory, BlockPos blockPos) {
        super(ModScreenHandlers.RESEARCH_TABLE, syncId);

        this.inventory = inventory;
        this.blockPos = blockPos;

        int tableX = 20;
        int tableY = 15;

        // Codex
        this.addSlot(new Slot(inventory, 0, tableX, tableY) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(numenology.item.ModItems.NUMEN_CODEX);
            }
        });

        // Paper
        this.addSlot(new Slot(inventory, 1, tableX + 20, tableY) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(net.minecraft.item.Items.PAPER);
            }
        });

        // Tools
        this.addSlot(new Slot(inventory, 2, tableX + 40, tableY) {


            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(numenology.item.ModItems.SCRIBER_TOOLS);
            }
        });

        // =========================
        // ✅ ИНВЕНТАРЬ (ЦЕНТР И СДВИГ ВНИЗ)
        // =========================

// Если invX и invY — это точка начала всей нарисованной сетки (включая серые бортики)
        int invX = 70;
        int invY = 154;

// Инвентарь игрока (3x9)
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9,
                        invX + j * 18,
                        invY + i * 18
                ));
            }
        }

// Хотбар
// Расстояние между инвентарем и хотбаром в 4 пикселя: (18 * 3) + 4 = 58
        for (int j = 0; j < 9; ++j) {
            this.addSlot(new Slot(playerInventory, j,
                    invX + j * 18,
                    invY + 58
            ));
        }
    }

    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        // Клиентский конструктор не знает позицию блока — проверка только на сервере
        if (blockPos == null) return true;

        if (!(player.getWorld().getBlockEntity(blockPos) instanceof ResearchTableBlockEntity)) {
            return false;
        }

        return player.squaredDistanceTo(
                blockPos.getX() + 0.5,
                blockPos.getY() + 0.5,
                blockPos.getZ() + 0.5
        ) <= 64.0; // 8 блоков
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot == null || !slot.hasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getStack();
        result = stack.copy();

        if (index < 3) {
            // Из стола в инвентарь игрока
            if (!this.insertItem(stack, 3, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            // Из инвентаря игрока в слоты стола (canInsert отфильтрует предметы)
            if (!this.insertItem(stack, 0, 3, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }

        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTakeItem(player, stack);
        return result;
    }
}