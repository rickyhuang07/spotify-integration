package dev.spotifyintegration.ui;

import dev.spotifyintegration.SpotifyIntegration;
import dev.spotifyintegration.compat.InputScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HudEditorScreen extends InputScreen {
    private final SpotifyIntegration mod;
    private final Screen parent;
    private final HudEditorState gesture = new HudEditorState();

    public HudEditorScreen(SpotifyIntegration mod, Screen parent) {
        super(Text.literal("Edit Spotify HUD"));
        this.mod = mod;
        this.parent = parent;
    }

    @Override protected void init() {
        gesture.end();
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            gesture.end();
            mod.config().x = 0.02; mod.config().y = 0.90; mod.config().scale = 1;
        }).dimensions(10, 10, 60, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width - 70, 10, 60, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB00B110E);
        CardLayout layout = mod.card().layout(width, height);
        mod.card().draw(context, layout, -1, -1, false);
        drawHandles(context, layout, mouseX, mouseY);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 15, 0xFFF2F5F3);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Drag the card to move. Pull a corner to resize. Esc saves."),
                width / 2, 40, 0xFF9AA7A0);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawHandles(DrawContext context, CardLayout layout, int mouseX, int mouseY) {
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
    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
