package numenology.tag;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import numenology.Numenology;

public class ModTags {

    public static class Items {
        // --- 🌿 СЫРЬЁ ДЛЯ ПОЛУЧЕНИЯ СОКОВ / БРАГИ ---
        public static final TagKey<Item> FRUIT_SOURCES = createTag("fruit_sources");
        public static final TagKey<Item> FIELD_SOURCES = createTag("field_sources");
        public static final TagKey<Item> TURQUOISE_SOURCES = createTag("turquoise_sources");

        // --- 🧪 ГРУППЫ ФРАКЦИЙ ДИСТИЛЛЯТОВ ---
        public static final TagKey<Item> ETHER_FLASKS = createTag("ether_flasks");
        public static final TagKey<Item> ALCOHOL_FLASKS = createTag("alcohol_flasks");
        public static final TagKey<Item> OIL_FLASKS = createTag("oil_flasks");

        // --- 🌀 ВСЕ ЖИДКОСТИ, ПРИНИМАЕМЫЕ СМЕСИТЕЛЕМ В СЛОТ 0 ---
        public static final TagKey<Item> MIXER_FLUIDS = createTag("mixer_fluids");

        private static TagKey<Item> createTag(String name) {
            return TagKey.of(RegistryKeys.ITEM, new Identifier(Numenology.MOD_ID, name));
        }
    }
}