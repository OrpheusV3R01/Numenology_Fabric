package numenology.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import numenology.Numenology;

public class ModEffects {

    public static final StatusEffect CONCUSSION = registerEffect(
            "concussion",
            new ConcussionStatusEffect()
    );

    private static StatusEffect registerEffect(String name, StatusEffect effect) {
        return Registry.register(
                Registries.STATUS_EFFECT,
                new Identifier(Numenology.MOD_ID, name),
                effect
        );
    }

    public static void registerEffects() {
        Numenology.LOGGER.info("Registering status effects for " + Numenology.MOD_ID);
    }
}