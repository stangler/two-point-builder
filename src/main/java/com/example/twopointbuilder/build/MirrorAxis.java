package com.example.twopointbuilder.build;

/**
 * Mirror axis enum
 * NONE : no mirroring
 * X    : mirrors along the Z direction around the player position (east-west symmetry)
 * Z    : mirrors along the X direction around the player position (north-south symmetry)
 * XZ   : mirrors on both axes (4-way symmetry)
 */
public enum MirrorAxis {
    NONE("None"),
    X("X-Axis"),
    Z("Z-Axis"),
    XZ("X+Z Axes");

    private final String displayName;

    MirrorAxis(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Cycles to the next mirror axis */
    public MirrorAxis next() {
        MirrorAxis[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
