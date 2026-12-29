package dev.spotifyintegration.media;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;

import javax.imageio.ImageIO;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/** Decode off-thread, upload and destroy textures on Minecraft's render thread. */
public final class AlbumArt implements AutoCloseable {
    private final MinecraftClient client;
    private final Logger logger;
    private final ExecutorService decoder = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Spotify album art");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicLong generation = new AtomicLong();
    private byte[] source;
    private Identifier texture;
    private boolean closed;

    public AlbumArt(MinecraftClient client, Logger logger) { this.client = client; this.logger = logger; }

    public Identifier texture() { return texture; }

    public void update(byte[] bytes) {
        if (closed || source == bytes) return;
        source = bytes;
        long request = generation.incrementAndGet();
        destroy();
        if (bytes == null) return;
        decoder.execute(() -> {
            try {
                // MediaSession already limits input to 4 MiB. Inspect dimensions before decoding.
                BufferedImage original;
                try (var input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
                    var readers = ImageIO.getImageReaders(input);
                    if (!readers.hasNext()) return;
                    var reader = readers.next();
                    try {
                        reader.setInput(input);
                        if (reader.getWidth(0) > 4096 || reader.getHeight(0) > 4096) return;
                        original = reader.read(0);
                    } finally { reader.dispose(); }
                }
                BufferedImage resized = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
                var graphics = resized.createGraphics();
                try {
                    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    int side = Math.min(original.getWidth(), original.getHeight());
                    int sx = (original.getWidth() - side) / 2, sy = (original.getHeight() - side) / 2;
                    graphics.drawImage(original, 0, 0, 64, 64, sx, sy, sx + side, sy + side, null);
                } finally { graphics.dispose(); }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                ImageIO.write(resized, "PNG", output);
                byte[] png = output.toByteArray();
                client.execute(() -> {
                    if (closed || generation.get() != request) return;
                    try {
                        NativeImage image = NativeImage.read(png);
                        NativeImageBackedTexture uploaded = new NativeImageBackedTexture(image);
                        texture = client.getTextureManager().registerDynamicTexture("spotify_album", uploaded);
                    } catch (Exception e) { logger.debug("Could not upload album art", e); }
                });
            } catch (Exception e) { logger.debug("Could not decode album art", e); }
        });
    }

    private void destroy() {
        if (texture != null) { client.getTextureManager().destroyTexture(texture); texture = null; }
    }

    @Override public void close() {
        closed = true;
        generation.incrementAndGet();
        decoder.shutdownNow();
        destroy();
    }
}
