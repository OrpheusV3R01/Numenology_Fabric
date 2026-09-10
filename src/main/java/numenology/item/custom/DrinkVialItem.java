package numenology.item.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import numenology.item.ModItems;

public class DrinkVialItem extends Item {

    public DrinkVialItem(Settings settings) {
        super(settings);
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);

        // Возвращаем пустой стеклянный флакон
        if (user instanceof PlayerEntity player && !player.getAbilities().creativeMode) {
            if (stack.isEmpty()) {
                return new ItemStack(ModItems.GLASS_VIAL);
            }
            if (!player.getInventory().insertStack(new ItemStack(ModItems.GLASS_VIAL))) {
                player.dropItem(new ItemStack(ModItems.GLASS_VIAL), false);
            }
        }
        return result;
    }
}