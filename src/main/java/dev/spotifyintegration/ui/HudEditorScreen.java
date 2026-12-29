package dev.spotifyintegration.ui;

import dev.spotifyintegration.SpotifyIntegration;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HudEditorScreen extends Screen {
    private final SpotifyIntegration mod;
    private final Screen parent;
    private boolean dragging;
    private double grabX, grabY;

    public HudEditorScreen(SpotifyIntegration mod, Screen parent) {
        super(Text.literal("Move Spotify HUD"));
        this.mod = mod;
        this.parent = parent;
    }

    @Override protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            mod.config().x = 0.02; mod.config().y = 0.90; mod.config().scale = 1;
        }).dimensions(10, 10, 60, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width - 70, 10, 60, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB00B110E);
        mod.card().draw(context, mod.card().layout(width, height), -1, -1, false);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 15, 0xFFF2F5F3);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Drag anywhere on the card. Esc saves and returns."),
                width / 2, 40, 0xFF9AA7A0);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) return true;
        CardLayout layout = mod.card().layout(width, height);
        if (button != 0 || !layout.contains(x, y)) return false;
        dragging = true;
        grabX = x - layout.x(); grabY = y - layout.y();
        return true;
    }

    @Override public boolean mouseDragged(double x, double y, int button, double deltaX, double deltaY) {
        if (dragging && button == 0) {
            CardLayout layout = mod.card().layout(width, height);
            mod.config().x = CardLayout.normalized(x - grabX, width - Math.ceil(CardLayout.WIDTH * layout.scale()));
            mod.config().y = CardLayout.normalized(y - grabY, height - Math.ceil(CardLayout.HEIGHT * layout.scale()));
            return true;
        }
        return super.mouseDragged(x, y, button, deltaX, deltaY);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        if (button == 0 && dragging) { dragging = false; return true; }
        return super.mouseReleased(x, y, button);
    }

    @Override public void removed() { mod.config().save(SpotifyIntegration.LOGGER); }
    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
