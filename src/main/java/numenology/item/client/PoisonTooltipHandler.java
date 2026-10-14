package numenology.item.client;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class PoisonTooltipHandler {
    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (stack.hasNbt() && stack.getNbt().contains("NumenologyPoison")) {
                var poisonNbt = stack.getNbt().getCompound("NumenologyPoison");
                int charges = poisonNbt.getInt("Charges");
                String type = poisonNbt.getString("Type");

                // Динамический ключ для названия самого яда
                String poisonNameKey = "poison.numenology." + type;

                // Используем общий ключ для тултипа смазки с аргументами под локализацию
                lines.add(Text.translatable(
                        "tooltip.numenology.poisoned",
                        Text.translatable(poisonNameKey).formatted(Formatting.GREEN),
                        charges
                ).formatted(Formatting.DARK_GREEN));
            }
        });
    }
}