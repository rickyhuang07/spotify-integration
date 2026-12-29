package dev.spotifyintegration.compat;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class AlbumTextures {
    private AlbumTextures() {}

    public static Identifier upload(Minecraft client, NativeImage image) {
        Identifier id = Identifier.fromNamespaceAndPath("spotify_integration", "album");
        client.getTextureManager().register(id, new DynamicTexture(() -> "Spotify album", image));
        return id;
    }
}
