package numenology.block.custom;

import net.minecraft.util.StringIdentifiable;

public enum PressHeadType implements StringIdentifiable {
    NONE("none"),
    HEMATITE("hematite"),
    IRON("iron"),
    NUMEN("numen");

    private final String name;

    PressHeadType(String name) {
        this.name = name;
    }

    @Override
    public String asString() {
        return this.name;
    }
}