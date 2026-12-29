package dev.spotifyintegration.ui;

import dev.spotifyintegration.SpotifyIntegration;
import dev.spotifyintegration.compat.InputScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class SpotifyScreen extends InputScreen {
    private final SpotifyIntegration mod;
    private final Screen parent;

    public SpotifyScreen(SpotifyIntegration mod, Screen parent) {
        super(Text.literal("Spotify Integration"));
        this.mod = mod;
        this.parent = parent;
    }

    @Override protected void init() {
        int left = width / 2 - 146, top = 57;
        addDrawableChild(ButtonWidget.builder(toggle("HUD", mod.config().enabled), b -> {
            mod.config().enabled = !mod.config().enabled;
            b.setMessage(toggle("HUD", mod.config().enabled));
        }).dimensions(left, top, 142, 20).build());
        addDrawableChild(ButtonWidget.builder(toggle("Hide paused", mod.config().hideWhenPaused), b -> {
            mod.config().hideWhenPaused = !mod.config().hideWhenPaused;
            b.setMessage(toggle("Hide paused", mod.config().hideWhenPaused));
        }).dimensions(left + 150, top, 142, 20).build());
        addDrawableChild(ButtonWidget.builder(sourceLabel(), b -> {
            mod.config().spotifyOnly = !mod.config().spotifyOnly;
            mod.media().setSpotifyOnly(mod.config().spotifyOnly);
            b.setMessage(sourceLabel());
        }).dimensions(left, top + 26, 142, 20).build());
        addDrawableChild(ButtonWidget.builder(toggle("Menu button", mod.config().menuButton), b -> {
            mod.config().menuButton = !mod.config().menuButton;
            b.setMessage(toggle("Menu button", mod.config().menuButton));
        }).dimensions(left + 150, top + 26, 142, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Smaller"), b -> resize(-0.1))
                .dimensions(left, top + 52, 69, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Larger"), b -> resize(0.1))
                .dimensions(left + 73, top + 52, 69, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Move / resize HUD"), b -> {
            if (client != null) client.setScreen(new HudEditorScreen(mod, this));
        }).dimensions(left + 150, top + 52, 142, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 50, height - 28, 100, 20).build());
    }

    private Text sourceLabel() { return Text.literal(mod.config().spotifyOnly ? "Source: Spotify" : "Source: all media"); }
    private static Text toggle(String label, boolean state) { return Text.literal(label + ": " + (state ? "ON" : "OFF")); }
    private void resize(double delta) { mod.config().scale = Math.clamp(mod.config().scale + delta, CardLayout.MIN_SCALE, CardLayout.MAX_SCALE); }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xF00B110E);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 17, 0xFFF2F5F3);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Desktop playback, inside Minecraft. Click the card to control."),
                width / 2, 35, 0xFF9AA7A0);
        super.render(context, mouseX, mouseY, delta);
        mod.card().draw(context, previewLayout(), mouseX, mouseY, true);
        String problem = mod.media().problem();
        if (problem != null) {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(problem), width / 2, height - 39, 0xFFFFB87A);
        }
    }

    @Override protected boolean onCardClick(double mouseX, double mouseY, int button) {
        return button == 0 && mod.card().click(previewLayout(), mouseX, mouseY);
    }

    private CardLayout previewLayout() {
        double scale = Math.min(1, Math.min((width - 24) / (double) CardLayout.WIDTH,
                Math.max(20, height - 180) / (double) CardLayout.HEIGHT));
        int x = (int) ((width - CardLayout.WIDTH * scale) / 2);
        return new CardLayout(x, 140, scale);
    }

    @Override public void removed() { mod.config().save(SpotifyIntegration.LOGGER); }
    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
