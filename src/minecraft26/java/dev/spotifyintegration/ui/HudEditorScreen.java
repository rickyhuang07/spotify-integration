package dev.spotifyintegration.ui;

import dev.spotifyintegration.SpotifyIntegration;
import dev.spotifyintegration.compat.InputScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends InputScreen {
    private final SpotifyIntegration mod;
    private final Screen parent;
    private boolean dragging;
    private double grabX, grabY;

    public HudEditorScreen(SpotifyIntegration mod, Screen parent) {
        super(Component.literal("Move Spotify HUD"));
        this.mod = mod;
        this.parent = parent;
    }

    @Override protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
            mod.config().x = 0.02; mod.config().y = 0.90; mod.config().scale = 1;
        }).bounds(10, 10, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width - 70, 10, 60, 20).build());
    }

    @Override public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB00B110E);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        mod.card().draw(context, mod.card().layout(width, height), -1, -1, false);
        context.centeredText(font, title, width / 2, 15, 0xFFF2F5F3);
        context.centeredText(font, Component.literal("Drag anywhere on the card. Esc saves and returns."),
                width / 2, 40, 0xFF9AA7A0);
    }

    @Override protected boolean onCardClick(double x, double y, int button) {
        CardLayout layout = mod.card().layout(width, height);
        if (button != 0 || !layout.contains(x, y)) return false;
        dragging = true;
        grabX = x - layout.x(); grabY = y - layout.y();
        return true;
    }

    @Override protected boolean onCardDrag(double x, double y, int button, double deltaX, double deltaY) {
        if (dragging && button == 0) {
            CardLayout layout = mod.card().layout(width, height);
            mod.config().x = CardLayout.normalized(x - grabX, width - Math.ceil(CardLayout.WIDTH * layout.scale()));
            mod.config().y = CardLayout.normalized(y - grabY, height - Math.ceil(CardLayout.HEIGHT * layout.scale()));
            return true;
        }
        return false;
    }

    @Override protected boolean onCardRelease(double x, double y, int button) {
        if (button == 0 && dragging) { dragging = false; return true; }
        return false;
    }

    @Override public void removed() { mod.config().save(SpotifyIntegration.LOGGER); }
    @Override public void onClose() { if (minecraft != null) minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
