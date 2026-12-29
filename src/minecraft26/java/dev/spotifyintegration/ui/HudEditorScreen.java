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
    private final HudEditorState gesture = new HudEditorState();

    public HudEditorScreen(SpotifyIntegration mod, Screen parent) {
        super(Component.literal("Edit Spotify HUD"));
        this.mod = mod;
        this.parent = parent;
    }

    @Override protected void init() {
        gesture.end();
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
            gesture.end();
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
        CardLayout layout = mod.card().layout(width, height);
        mod.card().draw(context, layout, -1, -1, false);
        drawHandles(context, layout, mouseX, mouseY);
        context.centeredText(font, title, width / 2, 15, 0xFFF2F5F3);
        context.centeredText(font, Component.literal("Drag the card to move. Pull a corner to resize. Esc saves."),
                width / 2, 40, 0xFF9AA7A0);
    }

    private void drawHandles(GuiGraphicsExtractor context, CardLayout layout, int mouseX, int mouseY) {
        int left = layout.x(), top = layout.y();
        int right = (int) Math.ceil(layout.right()), bottom = (int) Math.ceil(layout.bottom());
        int border = MediaCard.GREEN;
        context.fill(left, top, right, top + 1, border);
        context.fill(left, bottom - 1, right, bottom, border);
        context.fill(left, top, left + 1, bottom, border);
        context.fill(right - 1, top, right, bottom, border);
        var hovered = HudEditorState.cornerAt(layout, mouseX, mouseY);
        for (var corner : HudEditorState.Corner.values()) {
            int x = corner.handleX(layout), y = corner.handleY(layout);
            int color = corner == hovered || corner == gesture.activeCorner() ? 0xFFFFFFFF : border;
            context.fill(x, y, x + HudEditorState.HANDLE_SIZE, y + HudEditorState.HANDLE_SIZE, color);
            context.fill(x + 2, y + 2, x + HudEditorState.HANDLE_SIZE - 2, y + HudEditorState.HANDLE_SIZE - 2, 0xFF13231A);
        }
    }

    @Override protected boolean onCardClick(double x, double y, int button) {
        return button == 0 && gesture.begin(mod.card().layout(width, height), x, y);
    }

    @Override protected boolean onCardDrag(double x, double y, int button, double deltaX, double deltaY) {
        if (button != 0) return false;
        CardLayout layout = gesture.drag(width, height, x, y);
        if (layout == null) return false;
        mod.config().scale = Math.max(CardLayout.MIN_SCALE, layout.scale());
        mod.config().x = CardLayout.normalized(layout.x(), width - Math.ceil(layout.width()));
        mod.config().y = CardLayout.normalized(layout.y(), height - Math.ceil(layout.height()));
        return true;
    }

    @Override protected boolean onCardRelease(double x, double y, int button) {
        return button == 0 && gesture.end();
    }

    @Override public void removed() { gesture.end(); mod.config().save(SpotifyIntegration.LOGGER); }
    @Override public void onClose() { if (minecraft != null) minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
