package dev.spotifyintegration.compat;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public final class KeyBindings {
    private KeyBindings() {}

    public static KeyBinding register(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name,
                InputUtil.Type.KEYSYM, code, "category.spotify_integration"));
    }
}
