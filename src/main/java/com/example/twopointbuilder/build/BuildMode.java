package com.example.twopointbuilder.build;

public enum BuildMode {
    NORMAL,
    BOX,
    ERASE_NORMAL,
    ERASE_BOX;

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

    /** Name shown in the HUD and logs */
    public String getDisplayName() {
        return switch (this) {
            case NORMAL       -> "Normal";
            case BOX          -> "Box";
            case ERASE_NORMAL -> "Erase: Normal";
            case ERASE_BOX    -> "Erase: Box";
        };
    }
}
