package dev.spotifyintegration.compat;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Minecraft 1.21.9+ wraps mouse coordinates and buttons in Click. */
public abstract class InputScreen extends Screen {
    protected InputScreen(Text title) { super(title); }

    protected boolean onCardClick(double x, double y, int button) { return false; }
    protected boolean onCardDrag(double x, double y, int button, double dx, double dy) { return false; }
    protected boolean onCardRelease(double x, double y, int button) { return false; }

    @Override public final boolean mouseClicked(Click click, boolean doubled) {
        return super.mouseClicked(click, doubled) || onCardClick(click.x(), click.y(), click.button());
    }

    @Override public final boolean mouseDragged(Click click, double dx, double dy) {
        return onCardDrag(click.x(), click.y(), click.button(), dx, dy) || super.mouseDragged(click, dx, dy);
    }

    @Override public final boolean mouseReleased(Click click) {
        return onCardRelease(click.x(), click.y(), click.button()) || super.mouseReleased(click);
    }
}
