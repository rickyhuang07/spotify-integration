package dev.spotifyintegration.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HudEditorStateTest {
    @Test void eachCornerResizesSmoothlyWithTheOppositeCornerFixed() {
        CardLayout original = new CardLayout(400, 250, 1);
        for (var corner : HudEditorState.Corner.values()) {
            HudEditorState state = new HudEditorState();
            double x = corner.x(original), y = corner.y(original);
            assertTrue(state.begin(original, x, y));
            assertSame(corner, state.activeCorner());
            boolean left = x == original.x(), top = y == original.y();
            CardLayout resized = state.drag(1600, 900,
                    x + (left ? -1 : 1) * CardLayout.WIDTH * 0.37,
                    y + (top ? -1 : 1) * CardLayout.HEIGHT * 0.37);
            assertEquals(1.37, resized.scale(), 0.000001);
            assertEquals(left ? original.right() : original.x(), left ? resized.right() : resized.x(), 1);
            assertEquals(top ? original.bottom() : original.y(), top ? resized.bottom() : resized.y(), 1);
            assertEquals(CardLayout.WIDTH / (double) CardLayout.HEIGHT, resized.width() / resized.height(), 0.000001);
        }
    }

    @Test void grabbingInsideAHandleDoesNotSnapTheCard() {
        CardLayout original = new CardLayout(150, 200, 1.23);
        for (var corner : HudEditorState.Corner.values()) {
            var state = new HudEditorState();
            double x = corner.handleX(original) + 3, y = corner.handleY(original) + 3;
            assertTrue(state.begin(original, x, y));
            assertEquals(original, state.drag(1600, 900, x, y));
        }
    }

    @Test void resizingClampsAtTheScreenBoundsFromEveryCorner() {
        CardLayout original = new CardLayout(300, 200, 1);
        for (var corner : HudEditorState.Corner.values()) {
            var state = new HudEditorState();
            double x = corner.x(original), y = corner.y(original);
            state.begin(original, x, y);
            CardLayout resized = state.drag(854, 480,
                    x == original.x() ? -10000 : 10000, y == original.y() ? -10000 : 10000);
            assertTrue(resized.x() >= 0 && resized.y() >= 0);
            assertTrue(resized.right() <= 854 && resized.bottom() <= 480);
        }
    }

    @Test void shrinkingCannotInvertTheCardAndGrowingHasAnUpperLimit() {
        var state = new HudEditorState();
        var original = new CardLayout(100, 100, 1);
        state.begin(original, original.right(), original.bottom());
        assertEquals(CardLayout.MIN_SCALE, state.drag(4000, 3000, -10000, -10000).scale());
        assertEquals(CardLayout.MAX_SCALE, state.drag(4000, 3000, 10000, 10000).scale());
    }

    @Test void resizeWorksOnAViewportSmallerThanTheMinimumCard() {
        var state = new HudEditorState();
        var original = CardLayout.at(100, 50, 0, 0, 1);
        state.begin(original, original.right(), original.bottom());
        var resized = state.drag(100, 50, 500, 500);
        assertTrue(resized.scale() > 0);
        assertTrue(resized.right() <= 100 && resized.bottom() <= 50);
    }

    @Test void bodyDraggingKeepsItsSizeAndClampsItsPosition() {
        var state = new HudEditorState();
        var original = new CardLayout(100, 100, 1.25);
        assertTrue(state.begin(original, 120, 120));
        assertNull(state.activeCorner());
        var moved = state.drag(854, 480, 160, 90);
        assertEquals(new CardLayout(140, 70, 1.25), moved);
        var clamped = state.drag(854, 480, 10000, -10000);
        assertEquals(new CardLayout(504, 0, 1.25), clamped);
    }

    @Test void releaseStopsResizingAndClicksAwayFromCardAreIgnored() {
        var state = new HudEditorState();
        var layout = new CardLayout(100, 100, 1);
        assertFalse(state.begin(layout, 10, 10));
        assertNull(state.drag(854, 480, 500, 500));
        assertTrue(state.begin(layout, layout.right(), layout.bottom()));
        assertTrue(state.end());
        assertNull(state.activeCorner());
        assertNull(state.drag(854, 480, 500, 500));
        assertFalse(state.end());
    }

    @Test void cornerHitTargetsRemainUsableWhenCardTouchesTheWindowEdges() {
        var layout = new CardLayout(0, 0, 1);
        assertSame(HudEditorState.Corner.TOP_LEFT, HudEditorState.cornerAt(layout, 3, 3));
        assertSame(HudEditorState.Corner.BOTTOM_RIGHT, HudEditorState.cornerAt(layout, 277, 89));
    }
}
