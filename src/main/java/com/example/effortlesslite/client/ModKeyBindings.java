package com.example.effortlesslite.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * キーバインドの定義と登録
 *
 * デフォルトキー:
 *  [G]      : ビルドモード切り替え
 *  [H]      : ミラー軸切り替え
 *  [Z]      : Undo
 *  [Y]      : Redo
 *  [Escape] : ビルドキャンセル
 */
public class ModKeyBindings {

    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath("effortlesslite", "category"));

    /** ビルドモードの循環切り替え */
    public static final KeyMapping MODE_TOGGLE = new KeyMapping(
            "key.effortlesslite.mode_toggle",
            InputConstants.KEY_G,
            CATEGORY
    );

    /** ミラー軸の循環切り替え */
    public static final KeyMapping MIRROR_TOGGLE = new KeyMapping(
            "key.effortlesslite.mirror_toggle",
            InputConstants.KEY_H,
            CATEGORY
    );

    /** Undo (直前の配置を取り消す) */
    public static final KeyMapping UNDO = new KeyMapping(
            "key.effortlesslite.undo",
            InputConstants.KEY_Z,
            CATEGORY
    );

    /** Redo (取り消した配置をやり直す) */
    public static final KeyMapping REDO = new KeyMapping(
            "key.effortlesslite.redo",
            InputConstants.KEY_Y,
            CATEGORY
    );

    /** 始点をリセットしてビルドをキャンセルする */
    public static final KeyMapping CANCEL = new KeyMapping(
            "key.effortlesslite.cancel",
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
