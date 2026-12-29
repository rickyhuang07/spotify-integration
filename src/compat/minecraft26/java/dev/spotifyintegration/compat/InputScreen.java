package dev.spotifyintegration.compat;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Route Minecraft 26.1.1 mouse events to the shared coordinate-based handlers. */
public abstract class InputScreen extends Screen {
    protected InputScreen(Component title) { super(title); }

    protected boolean onCardClick(double x, double y, int button) { return false; }
    protected boolean onCardDrag(double x, double y, int button, double dx, double dy) { return false; }
    protected boolean onCardRelease(double x, double y, int button) { return false; }

    @Override public final boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        return super.mouseClicked(click, doubled) || onCardClick(click.x(), click.y(), click.button());
    }

    @Override public final boolean mouseDragged(MouseButtonEvent click, double dx, double dy) {
        return onCardDrag(click.x(), click.y(), click.button(), dx, dy) || super.mouseDragged(click, dx, dy);
    }

    @Override public final boolean mouseReleased(MouseButtonEvent click) {
        return onCardRelease(click.x(), click.y(), click.button()) || super.mouseReleased(click);
    }
}
