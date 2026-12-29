package dev.spotifyintegration.ui;

import dev.spotifyintegration.SpotifyIntegration;
import dev.spotifyintegration.compat.InputScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class SpotifyScreen extends InputScreen {
    private final SpotifyIntegration mod;
    private final Screen parent;

    public SpotifyScreen(SpotifyIntegration mod, Screen parent) {
        super(Component.literal("Spotify Integration"));
        this.mod = mod;
        this.parent = parent;
    }

    @Override protected void init() {
        int left = width / 2 - 146, top = 57;
        addRenderableWidget(Button.builder(toggle("HUD", mod.config().enabled), b -> {
            mod.config().enabled = !mod.config().enabled;
            b.setMessage(toggle("HUD", mod.config().enabled));
        }).bounds(left, top, 142, 20).build());
        addRenderableWidget(Button.builder(toggle("Hide paused", mod.config().hideWhenPaused), b -> {
            mod.config().hideWhenPaused = !mod.config().hideWhenPaused;
            b.setMessage(toggle("Hide paused", mod.config().hideWhenPaused));
        }).bounds(left + 150, top, 142, 20).build());
        addRenderableWidget(Button.builder(sourceLabel(), b -> {
            mod.config().spotifyOnly = !mod.config().spotifyOnly;
            mod.media().setSpotifyOnly(mod.config().spotifyOnly);
            b.setMessage(sourceLabel());
        }).bounds(left, top + 26, 142, 20).build());
        addRenderableWidget(Button.builder(toggle("Menu button", mod.config().menuButton), b -> {
            mod.config().menuButton = !mod.config().menuButton;
            b.setMessage(toggle("Menu button", mod.config().menuButton));
        }).bounds(left + 150, top + 26, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Smaller"), b -> resize(-0.1))
                .bounds(left, top + 52, 69, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Larger"), b -> resize(0.1))
                .bounds(left + 73, top + 52, 69, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Move / resize HUD"), b -> {
            if (minecraft != null) minecraft.setScreen(new HudEditorScreen(mod, this));
        }).bounds(left + 150, top + 52, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 50, height - 28, 100, 20).build());
    }

    private Component sourceLabel() { return Component.literal(mod.config().spotifyOnly ? "Source: Spotify" : "Source: all media"); }
    private static Component toggle(String label, boolean state) { return Component.literal(label + ": " + (state ? "ON" : "OFF")); }
    private void resize(double delta) { mod.config().scale = Math.clamp(mod.config().scale + delta, CardLayout.MIN_SCALE, CardLayout.MAX_SCALE); }

    @Override public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xF00B110E);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.centeredText(font, title, width / 2, 17, 0xFFF2F5F3);
        context.centeredText(font, Component.literal("Desktop playback, inside Minecraft. Click the card to control."),
                width / 2, 35, 0xFF9AA7A0);
        mod.card().draw(context, previewLayout(), mouseX, mouseY, true);
        String problem = mod.media().problem();
        if (problem != null) {
            context.centeredText(font, Component.literal(problem), width / 2, height - 39, 0xFFFFB87A);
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
    @Override public void onClose() { if (minecraft != null) minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
