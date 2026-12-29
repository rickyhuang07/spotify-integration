package dev.spotifyintegration.compat;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;

public final class KeyBindings {
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("spotify_integration", "controls"));

    private KeyBindings() {}

    public static KeyBinding register(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, CATEGORY));
    }
}
