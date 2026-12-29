package dev.spotifyintegration.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardLayoutTest {
    @Test void bottomRightAnchorKeepsEntireCardVisibleAtEveryGuiScale() {
        for (int[] size : new int[][]{{1920, 1080}, {854, 480}, {320, 240}, {140, 80}}) {
            for (double scale : new double[]{0.65, 1, 1.75}) {
                CardLayout layout = CardLayout.at(size[0], size[1], 1, 1, scale);
                assertTrue(layout.x() >= 0 && layout.y() >= 0);
                assertTrue(layout.x() + CardLayout.WIDTH * layout.scale() <= size[0] + 0.001);
                assertTrue(layout.y() + CardLayout.HEIGHT * layout.scale() <= size[1] + 0.001);
            }
        }
    }

    @Test void clicksConvertFromScreenCoordinatesAtNonDefaultScale() {
        CardLayout layout = new CardLayout(37, 92, 1.5);
        assertEquals(94, layout.localX(178));
        assertEquals(54, layout.localY(173));
        assertTrue(layout.contains(178, 173));
        assertFalse(layout.contains(36, 92));
        assertFalse(layout.contains(457, 92));
    }

    @Test void dragCoordinatesClampToScreenEvenWhenCardFillsScreen() {
        assertEquals(0, CardLayout.normalized(-20, 500));
        assertEquals(1, CardLayout.normalized(600, 500));
        assertEquals(0.5, CardLayout.normalized(250, 500));
        assertEquals(0, CardLayout.normalized(20, 0));
    }

    @Test void timeFormattingHandlesUnknownNegativeAndLongDurations() {
        assertEquals("0:00", CardLayout.time(-1));
        assertEquals("0:59", CardLayout.time(59999));
        assertEquals("1:00", CardLayout.time(60000));
        assertEquals("123:04", CardLayout.time(7384000));
    }
}
