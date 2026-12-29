package dev.spotifyintegration.ui;

import dev.spotifyintegration.SpotifyIntegration;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.polyfrost.mediasession.MediaCommand;
import org.polyfrost.mediasession.MediaInfo;

public final class MediaCard {
    public static final int GREEN = 0xFF1ED760;
    private static final int WHITE = 0xFFF3F5F4;
    private static final int MUTED = 0xFF9AA7A0;
    private final SpotifyIntegration mod;

    public MediaCard(SpotifyIntegration mod) { this.mod = mod; }

    public CardLayout layout(int width, int height) {
        var config = mod.config();
        return CardLayout.at(width, height, config.x, config.y, config.scale);
    }

    public void draw(DrawContext context, CardLayout layout, double mouseX, double mouseY, boolean interactive) {
        var font = MinecraftClient.getInstance().textRenderer;
        MediaInfo info = mod.media().current();
        boolean playing = info != null && info.getPlaying();
        var matrix = context.getMatrices();
        matrix.push();
        matrix.translate(layout.x(), layout.y(), 0);
        matrix.scale((float) layout.scale(), (float) layout.scale(), 1);
        rounded(context, 0, 2, 280, 92, 9, 0x66000000);
        rounded(context, 0, 0, 280, 92, 9, 0xF0161C19);
        context.fill(12, 0, 268, 1, 0xFF2F3A34);
        context.drawText(font, mod.config().spotifyOnly ? "SPOTIFY" : "NOW PLAYING", 12, 9, GREEN, false);
        String state = info == null ? "WAITING" : playing ? "PLAYING" : "PAUSED";
        context.drawText(font, state, 268 - font.getWidth(state), 9, MUTED, false);

        rounded(context, 12, 26, 44, 44, 5, 0xFF263A2E);
        Identifier art = mod.art().texture();
        if (art != null && info != null) {
            context.drawTexture(art, 12, 26, 44, 44, 0, 0, 64, 64, 64, 64);
        } else {
            context.fill(27, 38, 30, 55, GREEN);
            context.fill(30, 38, 42, 41, GREEN);
            context.fill(39, 38, 42, 52, GREEN);
            rounded(context, 22, 52, 8, 5, 2, GREEN);
            rounded(context, 34, 49, 8, 5, 2, GREEN);
        }

        String title = info == null ? "Open Spotify and play a track" : info.getDisplayTitle();
        String artist = info == null ? "Press M for controls and settings" : info.getArtist();
        context.drawText(font, fit(title, 200), 66, 28, WHITE, false);
        context.drawText(font, fit(artist.isBlank() ? "Unknown artist" : artist, 200), 66, 41, MUTED, false);

        for (int button = 0; button < 3; button++) {
            int x = 66 + button * 28;
            MediaCommand command = command(button);
            boolean enabled = mod.media().canSend(command);
            boolean hover = interactive && within(layout.localX(mouseX), layout.localY(mouseY), x, 54, 24, 17);
            rounded(context, x, 54, 24, 17, 4,
                    button == 1 ? (hover && enabled ? 0xFF62EB92 : GREEN) : hover && enabled ? 0xFF35473B : 0xFF26342C);
            int color = button == 1 ? 0xFF13231A : enabled ? WHITE : 0xFF647168;
            if (button == 1) {
                if (playing) {
                    context.fill(x + 8, 59, x + 11, 66, color);
                    context.fill(x + 14, 59, x + 17, 66, color);
                } else triangle(context, x + 9, 58, false, color);
            } else {
                boolean reverse = button == 0;
                triangle(context, x + 9, 58, reverse, color);
                int bar = reverse ? x + 7 : x + 17;
                context.fill(bar, 58, bar + 2, 67, color);
            }
        }
        String elapsed = info == null ? "0:00" : CardLayout.time(info.positionAt(System.currentTimeMillis()));
        String duration = info == null || info.getLengthMs() <= 0 ? "--:--" : CardLayout.time(info.getLengthMs());
        context.drawText(font, elapsed + " / " + duration, 158, 59, MUTED, false);

        rounded(context, 12, 79, 256, 3, 1, 0xFF3A463F);
        if (info != null && info.getLengthMs() > 0) {
            double fraction = Math.clamp(info.positionAt(System.currentTimeMillis()) / (double) info.getLengthMs(), 0, 1);
            int progress = (int) (256 * fraction);
            if (progress > 0) context.fill(12, 79, 12 + progress, 82, GREEN);
        }
        matrix.pop();
    }

    public boolean click(CardLayout layout, double mouseX, double mouseY) {
        double x = layout.localX(mouseX), y = layout.localY(mouseY);
        for (int index = 0; index < 3; index++) {
            if (within(x, y, 66 + index * 28, 54, 24, 17)) {
                mod.media().send(command(index));
                return true;
            }
        }
        if (within(x, y, 12, 75, 256, 12)) {
            mod.media().seek((x - 12) / 256);
            return true;
        }
        return false;
    }

    private static MediaCommand command(int index) {
        return switch (index) { case 0 -> MediaCommand.Previous; case 1 -> MediaCommand.Toggle; default -> MediaCommand.Next; };
    }

    private static boolean within(double x, double y, int left, int top, int width, int height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }

    private static String fit(String text, int width) {
        var font = MinecraftClient.getInstance().textRenderer;
        return font.getWidth(text) <= width ? text : font.trimToWidth(text, width - font.getWidth("...")) + "...";
    }

    public static void rounded(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        for (int row = 0; row < height; row++) {
            int dy = Math.max(radius - row - 1, row - (height - radius));
            int inset = dy < 0 ? 0 : radius - (int) Math.sqrt(radius * radius - dy * dy);
            context.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    private static void triangle(DrawContext context, int x, int y, boolean reverse, int color) {
        for (int row = 0; row < 9; row++) {
            int width = 7 - Math.abs(4 - row);
            context.fill(reverse ? x + 7 - width : x, y + row, reverse ? x + 7 : x + width, y + row + 1, color);
        }
    }
}
