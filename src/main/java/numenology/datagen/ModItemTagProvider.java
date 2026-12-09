package numenology.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;
import numenology.item.ModItems;
import numenology.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends FabricTagProvider.ItemTagProvider {

    public ModItemTagProvider(FabricDataOutput output,
                              CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup arg) {

        // 🛡 Металлическая броня, которая реагирует на магнитную аномалию.
        // Золото и медь намеренно не включены.
        getOrCreateTagBuilder(ModTags.Items.MAGNETIC_ARMOR)
                .add(Items.IRON_HELMET)
                .add(Items.IRON_CHESTPLATE)
                .add(Items.IRON_LEGGINGS)
                .add(Items.IRON_BOOTS)
                .add(Items.CHAINMAIL_HELMET)
                .add(Items.CHAINMAIL_CHESTPLATE)
                .add(Items.CHAINMAIL_LEGGINGS)
                .add(Items.CHAINMAIL_BOOTS)
                .add(Items.NETHERITE_HELMET)
                .add(Items.NETHERITE_CHESTPLATE)
                .add(Items.NETHERITE_LEGGINGS)
                .add(Items.NETHERITE_BOOTS)
                .add(ModItems.NUMEN_STEEL_HELMET)
                .add(ModItems.NUMEN_STEEL_CHESTPLATE)
                .add(ModItems.NUMEN_STEEL_LEGGINGS)
                .add(ModItems.NUMEN_STEEL_BOOTS)
                .add(ModItems.LAMELLAR_HELMET)
                .add(ModItems.LAMELLAR_CHESTPLATE)
                .add(ModItems.LAMELLAR_LEGGINGS)
                .add(ModItems.LAMELLAR_BOOTS);

        // ☠️ Оружие под смазывание ядом. Мечи, топоры и трезубцы дополнительно
        // ловятся проверкой по классу в рецепте; тег нужен для ледяного топора,
        // который наследуется от ToolItem, а не от AxeItem.
        // forceAddTag: ванильные теги swords/axes существуют в рантайме, но не
        // объявлены ни одним провайдером датагена, поэтому обычный addTag()
        // валится на «missing references».
        getOrCreateTagBuilder(ModTags.Items.POISONABLE_WEAPONS)
                .forceAddTag(ItemTags.SWORDS)
                .forceAddTag(ItemTags.AXES)
                .add(Items.TRIDENT)
                .add(ModItems.ICE_AXE);
    }
}
