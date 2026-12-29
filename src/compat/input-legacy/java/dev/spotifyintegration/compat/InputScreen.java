package dev.spotifyintegration.compat;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Translate Minecraft input into the shared card's coordinate-based handlers. */
public abstract class InputScreen extends Screen {
    protected InputScreen(Text title) { super(title); }

    protected boolean onCardClick(double x, double y, int button) { return false; }
    protected boolean onCardDrag(double x, double y, int button, double dx, double dy) { return false; }
    protected boolean onCardRelease(double x, double y, int button) { return false; }

    @Override public final boolean mouseClicked(double x, double y, int button) {
        return super.mouseClicked(x, y, button) || onCardClick(x, y, button);
    }

    @Override public final boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return onCardDrag(x, y, button, dx, dy) || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override public final boolean mouseReleased(double x, double y, int button) {
        return onCardRelease(x, y, button) || super.mouseReleased(x, y, button);
    }
}
