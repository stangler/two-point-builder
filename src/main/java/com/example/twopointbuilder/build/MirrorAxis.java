package com.example.twopointbuilder.build;

/**
 * Mirror axis enum
 * NONE : no mirroring
 * X    : mirrors along the Z direction around the player position (east-west symmetry)
 * Z    : mirrors along the X direction around the player position (north-south symmetry)
 * XZ   : mirrors on both axes (4-way symmetry)
 */
public enum MirrorAxis {
    NONE("hud.twopointbuilder.mirror.none"),
    X("hud.twopointbuilder.mirror.x"),
    Z("hud.twopointbuilder.mirror.z"),
    XZ("hud.twopointbuilder.mirror.xz");

    private final String translationKey;

    MirrorAxis(String translationKey) {
        this.translationKey = translationKey;
    }

    /** Translation key of the display name */
    public String getTranslationKey() {
        return translationKey;
    }

    /** Cycles to the next mirror axis */
    public MirrorAxis next() {
        MirrorAxis[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
