package numenology.block.custom;

import net.minecraft.util.StringIdentifiable;

public enum CubeState implements StringIdentifiable {
    OFF("off"),
    HEAD("head"),
    BODY("body"),
    TAILS("tails");

    private final String name;

    CubeState(String name) {
        this.name = name;
    }

    @Override
    public String asString() {
        return this.name;
    }
}