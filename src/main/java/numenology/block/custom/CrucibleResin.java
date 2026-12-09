package numenology.block.custom;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import numenology.item.ModItems;

/**
 * Связка «твёрдая смола → раствор в бюксе → состояние тигля».
 * Одна варка (три твёрдые смолы) даёт один бюкс раствора.
 */
public enum CrucibleResin {

    NUMEN("numen", ModItems.NUMEN_RESIN, ModItems.NUMEN_RESIN_SOLUTION, CrucibleState.NUMEN),
    UMBRA("umbra", ModItems.UMBRA_RESIN, ModItems.UMBRA_RESIN_SOLUTION, CrucibleState.UMBRA),
    LUMEN("lumen", ModItems.LUMEN_RESIN, ModItems.LUMEN_RESIN_SOLUTION, CrucibleState.LUMEN);

    private final String name;
    private final Item solidItem;
    private final Item solutionItem;
    private final CrucibleState state;

    CrucibleResin(String name, Item solidItem, Item solutionItem, CrucibleState state) {
        this.name = name;
        this.solidItem = solidItem;
        this.solutionItem = solutionItem;
        this.state = state;
    }

    public String getName() {
        return this.name;
    }

    public Item getSolidItem() {
        return this.solidItem;
    }

    public Item getSolutionItem() {
        return this.solutionItem;
    }

    public CrucibleState getState() {
        return this.state;
    }

    @Nullable
    public static CrucibleResin fromItem(ItemStack stack) {
        for (CrucibleResin kind : values()) {
            if (stack.isOf(kind.solidItem)) return kind;
        }
        return null;
    }

    @Nullable
    public static CrucibleResin fromSolutionItem(ItemStack stack) {
        for (CrucibleResin kind : values()) {
            if (stack.isOf(kind.solutionItem)) return kind;
        }
        return null;
    }

    @Nullable
    public static CrucibleResin fromState(CrucibleState state) {
        for (CrucibleResin kind : values()) {
            if (kind.state == state) return kind;
        }
        return null;
    }

    @Nullable
    public static CrucibleResin byName(String name) {
        for (CrucibleResin kind : values()) {
            if (kind.name.equals(name)) return kind;
        }
        return null;
    }
}
