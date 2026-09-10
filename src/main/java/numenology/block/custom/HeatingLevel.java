package numenology.block.custom;

import net.minecraft.util.StringIdentifiable;

public enum HeatingLevel implements StringIdentifiable {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    private final String name;

    HeatingLevel(String name) {
        this.name = name;
    }

    @Override
    public String asString() {
        return this.name;
    }
}