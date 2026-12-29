package dev.spotifyintegration.compat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

public final class AlbumTextures {
    private AlbumTextures() {}

    public static Identifier upload(MinecraftClient client, NativeImage image) {
        Identifier id = Identifier.of("spotify_integration", "album");
        client.getTextureManager().registerTexture(id, new NativeImageBackedTexture(() -> "Spotify album", image));
        return id;
    }
}
