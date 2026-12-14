package com.example.twopointbuilder.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;

public class ModKeyBindings {

    public static final String CATEGORY = "key.categories.twopointbuilder";

    public static final KeyMapping MODE_TOGGLE = new KeyMapping(
            "key.twopointbuilder.mode_toggle",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_G,
            CATEGORY
    );

    public static final KeyMapping MIRROR_TOGGLE = new KeyMapping(
            "key.twopointbuilder.mirror_toggle",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_H,
            CATEGORY
    );

    public static final KeyMapping UNDO = new KeyMapping(
            "key.twopointbuilder.undo",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_Z,
            CATEGORY
    );

    public static final KeyMapping REDO = new KeyMapping(
            "key.twopointbuilder.redo",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_Y,
            CATEGORY
    );

    public static final KeyMapping CANCEL = new KeyMapping(
            "key.twopointbuilder.cancel",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_ESCAPE,
            CATEGORY
    );

    public static void registerAll(net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(MODE_TOGGLE);
        event.register(MIRROR_TOGGLE);
        event.register(UNDO);
        event.register(REDO);
        event.register(CANCEL);
    }
}
