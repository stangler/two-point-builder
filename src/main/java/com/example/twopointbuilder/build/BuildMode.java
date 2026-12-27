package com.example.twopointbuilder.build;

public enum BuildMode {
    NORMAL("hud.twopointbuilder.mode.normal"),
    BOX("hud.twopointbuilder.mode.box"),
    ERASE_NORMAL("hud.twopointbuilder.mode.erase_normal"),
    ERASE_BOX("hud.twopointbuilder.mode.erase_box");

    private final String translationKey;

    BuildMode(String translationKey) {
        this.translationKey = translationKey;
    }

    /** Returns whether this is an erase mode */
    public boolean isErase() {
        return this.ordinal() >= ERASE_NORMAL.ordinal();
    }

    /**
     * Returns the corresponding base mode.
     * Even in erase modes, BlockCalculator computes positions using the base mode.
     */
    public BuildMode toBaseMode() {
        return switch (this) {
            case ERASE_NORMAL -> NORMAL;
            case ERASE_BOX    -> BOX;
            default           -> this;
        };
    }

    /** Advances to the next mode (G key) */
    public BuildMode next() {
        BuildMode[] values = BuildMode.values();
        return values[(this.ordinal() + 1) % values.length];
    }

    /** Translation key of the name shown in the HUD and messages */
    public String getTranslationKey() {
        return translationKey;
    }
}
