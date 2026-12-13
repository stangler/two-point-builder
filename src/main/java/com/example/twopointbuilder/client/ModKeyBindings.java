package com.example.twopointbuilder.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * Key binding definitions and registration
 *
 * Default keys:
 *  [G]      : Cycle build mode
 *  [H]      : Cycle mirror axis
 *  [Z]      : Undo
 *  [Y]      : Redo
 *  [Escape] : Cancel build
 */
public class ModKeyBindings {

    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath("twopointbuilder", "category"));

    /** Cycles the build mode */
    public static final KeyMapping MODE_TOGGLE = new KeyMapping(
            "key.twopointbuilder.mode_toggle",
            InputConstants.KEY_G,
            CATEGORY
    );

    /** Cycles the mirror axis */
    public static final KeyMapping MIRROR_TOGGLE = new KeyMapping(
            "key.twopointbuilder.mirror_toggle",
            InputConstants.KEY_H,
            CATEGORY
    );

    /** Undo (reverts the last placement) */
    public static final KeyMapping UNDO = new KeyMapping(
            "key.twopointbuilder.undo",
            InputConstants.KEY_Z,
            CATEGORY
    );

    /** Redo (re-applies an undone placement) */
    public static final KeyMapping REDO = new KeyMapping(
            "key.twopointbuilder.redo",
            InputConstants.KEY_Y,
            CATEGORY
    );

    /** Resets the start point and cancels the build */
    public static final KeyMapping CANCEL = new KeyMapping(
            "key.twopointbuilder.cancel",
            InputConstants.KEY_ESCAPE,
            CATEGORY
    );

    public static void registerAll(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(MODE_TOGGLE);
        event.register(MIRROR_TOGGLE);
        event.register(UNDO);
        event.register(REDO);
        event.register(CANCEL);
    }
}
