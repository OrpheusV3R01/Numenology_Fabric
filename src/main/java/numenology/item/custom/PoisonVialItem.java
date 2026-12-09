package numenology.item.custom;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import numenology.entity.PoisonBottleEntity;
import numenology.item.ModItems;

import java.util.Locale;

public class PoisonVialItem extends Item {
    public enum PoisonType {
        NUMBNESS,       // Оцепенение: Numbness + Weakness
        CLOUDED_GAZE;   // Туманный взор: Blindness + Wither

        /** Стабильный строковый id — совпадает с ключами `poison.numenology.*`. */
        public String getId() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    /** Обратное преобразование строкового id; при неизвестном значении — NUMBNESS. */
    public static PoisonType byId(String id) {
        for (PoisonType type : PoisonType.values()) {
            if (type.getId().equals(id)) {
                return type;
            }
        }
        return PoisonType.NUMBNESS;
    }

    private final PoisonType type;

    public PoisonVialItem(Settings settings, PoisonType type) {
        super(settings);
        this.type = type;
    }

    public PoisonType getType() {
        return this.type;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_SPLASH_POTION_THROW, SoundCategory.PLAYERS,
                0.5F, 0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F));

        if (!world.isClient) {
            PoisonBottleEntity projectile = new PoisonBottleEntity(world, user, this.type);
            projectile.setItem(stack);
            projectile.setVelocity(user, user.getPitch(), user.getYaw(), -20.0F, 0.75F, 1.0F);
            world.spawnEntity(projectile);
        }

        user.incrementStat(Stats.USED.getOrCreateStat(this));
        if (!user.getAbilities().creativeMode) {
            stack.decrement(1);
        }

        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return new ItemStack(ModItems.GLASS_VIAL);
    }

}