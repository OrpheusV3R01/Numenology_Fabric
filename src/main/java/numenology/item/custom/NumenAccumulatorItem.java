package numenology.item.custom;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Накопитель Нумена. Хранит заряд в NBT и отдаёт его станциям
 * при нехватке энергии в чанке. Заряжается позже, на отдельной станции.
 */
public class NumenAccumulatorItem extends Item {

    /** Максимальный заряд накопителя в Плеро. */
    public static final int MAX_STORED = 1000;

    private static final String NBT_STORED = "Stored";

    public NumenAccumulatorItem(Settings settings) {
        super(settings);
    }

    // ===== ЗАРЯД =====

    public static int getStored(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        if (nbt == null || !nbt.contains(NBT_STORED)) return 0;
        return Math.max(0, Math.min(MAX_STORED, nbt.getInt(NBT_STORED)));
    }

    public static void setStored(ItemStack stack, int value) {
        int clamped = Math.max(0, Math.min(MAX_STORED, value));
        if (clamped == 0) {
            NbtCompound nbt = stack.getNbt();
            if (nbt != null) {
                nbt.remove(NBT_STORED);
                if (nbt.isEmpty()) stack.setNbt(null);
            }
            return;
        }
        stack.getOrCreateNbt().putInt(NBT_STORED, clamped);
    }

    /** Возвращает остаток, который не поместился. */
    public static int addStored(ItemStack stack, int amount) {
        if (amount <= 0) return 0;
        int current = getStored(stack);
        int accepted = Math.min(amount, MAX_STORED - current);
        setStored(stack, current + accepted);
        return amount - accepted;
    }

    /** Списывает заряд, если его хватает. */
    public static boolean consume(ItemStack stack, int amount) {
        if (amount <= 0) return true;
        int current = getStored(stack);
        if (current < amount) return false;
        setStored(stack, current - amount);
        return true;
    }

    // ===== ОТОБРАЖЕНИЕ =====

    @Override
    public boolean hasGlint(ItemStack stack) {
        return getStored(stack) > 0;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world,
                              List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable(
                "tooltip.numenology.numen_accumulator.stored",
                getStored(stack),
                MAX_STORED
        ).formatted(Formatting.GRAY));
    }
}
