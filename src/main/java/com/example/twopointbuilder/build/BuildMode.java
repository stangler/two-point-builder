package com.example.twopointbuilder.build;

public enum BuildMode {
    NORMAL,
    LINE,
    WALL,
    FLOOR,
    CUBE,
    ERASE_NORMAL,
    ERASE_LINE,
    ERASE_WALL,
    ERASE_FLOOR,
    ERASE_CUBE;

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
            case ERASE_LINE   -> LINE;
            case ERASE_WALL   -> WALL;
            case ERASE_FLOOR  -> FLOOR;
            case ERASE_CUBE   -> CUBE;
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
            case LINE         -> "Line";
            case WALL         -> "Wall";
            case FLOOR        -> "Floor";
            case CUBE         -> "Cube";
            case ERASE_NORMAL -> "Erase: Normal";
            case ERASE_LINE   -> "Erase: Line";
            case ERASE_WALL   -> "Erase: Wall";
            case ERASE_FLOOR  -> "Erase: Floor";
            case ERASE_CUBE   -> "Erase: Cube";
        };
    }
}
