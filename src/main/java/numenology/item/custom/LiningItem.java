package numenology.item.custom;

import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.UUID;
import java.util.function.Supplier;

public class LiningItem extends TrinketItem {
    // Фиксированный UUID для модификатора брони в слоте поддоспешника
    private static final UUID LINING_ARMOR_UUID = UUID.fromString("7a4b2c10-9e8d-4f3a-b5c6-d7e8f9a0b1c2");
    private static final UUID LINING_TOUGHNESS_UUID = UUID.fromString("8b5c3d21-af9e-504b-c6d7-e8f9a0b1c2d3");

    private final int armorValue;
    private final float toughnessValue;
    private final Supplier<Item> repairIngredientSupplier;

    public LiningItem(Settings settings, int armorValue, float toughnessValue, Supplier<Item> repairIngredientSupplier) {
        super(settings);
        this.armorValue = armorValue;
        this.toughnessValue = toughnessValue;
        this.repairIngredientSupplier = repairIngredientSupplier;
    }

    @Override
    public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID uuid) {
        Multimap<EntityAttribute, EntityAttributeModifier> modifiers = super.getModifiers(stack, slot, entity, uuid);

        if (this.armorValue > 0) {
            modifiers.put(
                    EntityAttributes.GENERIC_ARMOR,
                    new EntityAttributeModifier(
                            LINING_ARMOR_UUID,
                            "Lining armor bonus",
                            this.armorValue,
                            EntityAttributeModifier.Operation.ADDITION
                    )
            );
        }

        if (this.toughnessValue > 0.0f) {
            modifiers.put(
                    EntityAttributes.GENERIC_ARMOR_TOUGHNESS,
                    new EntityAttributeModifier(
                            LINING_TOUGHNESS_UUID,
                            "Lining toughness bonus",
                            this.toughnessValue,
                            EntityAttributeModifier.Operation.ADDITION
                    )
            );
        }

        return modifiers;
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        if (this.repairIngredientSupplier != null) {
            return ingredient.isOf(this.repairIngredientSupplier.get());
        }
        return super.canRepair(stack, ingredient);
    }
}