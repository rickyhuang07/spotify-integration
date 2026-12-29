package dev.spotifyintegration.ui;

/** Screen-coordinate move/resize gestures shared by all Minecraft versions. */
public final class HudEditorState {
    public static final int HANDLE_SIZE = 7;
    private static final int HANDLE_HIT_RADIUS = 9;

    public enum Corner {
        TOP_LEFT(true, true), TOP_RIGHT(false, true),
        BOTTOM_LEFT(true, false), BOTTOM_RIGHT(false, false);

        private final boolean left, top;
        Corner(boolean left, boolean top) { this.left = left; this.top = top; }
        public double x(CardLayout layout) { return left ? layout.x() : layout.right(); }
        public double y(CardLayout layout) { return top ? layout.y() : layout.bottom(); }
        public int handleX(CardLayout layout) {
            return left ? layout.x() : (int) Math.ceil(layout.right()) - HANDLE_SIZE;
        }
        public int handleY(CardLayout layout) {
            return top ? layout.y() : (int) Math.ceil(layout.bottom()) - HANDLE_SIZE;
        }
    }

    private CardLayout start;
    private Corner corner;
    private double pressX, pressY;

    public static Corner cornerAt(CardLayout layout, double x, double y) {
        for (Corner corner : Corner.values()) {
            if (Math.abs(x - corner.x(layout)) <= HANDLE_HIT_RADIUS
                    && Math.abs(y - corner.y(layout)) <= HANDLE_HIT_RADIUS) return corner;
        }
        return null;
    }

    public Corner activeCorner() { return corner; }

    public boolean begin(CardLayout layout, double x, double y) {
        end();
        Corner hit = cornerAt(layout, x, y);
        if (hit == null && !layout.contains(x, y)) return false;
        start = layout;
        corner = hit;
        pressX = x; pressY = y;
        return true;
    }

    public CardLayout drag(int screenWidth, int screenHeight, double mouseX, double mouseY) {
        if (start == null) return null;
        double dx = mouseX - pressX, dy = mouseY - pressY;
        if (corner == null) {
            return new CardLayout(clampPosition(start.x() + dx, screenWidth - Math.ceil(start.width())),
                    clampPosition(start.y() + dy, screenHeight - Math.ceil(start.height())), start.scale());
        }

        // Project the pointer delta onto the card diagonal; the opposite corner stays fixed.
        double anchorX = corner.left ? start.right() : start.x();
        double anchorY = corner.top ? start.bottom() : start.y();
        double maxWidth = corner.left ? anchorX : screenWidth - anchorX;
        double maxHeight = corner.top ? anchorY : screenHeight - anchorY;
        double maximum = Math.min(CardLayout.MAX_SCALE,
                Math.min(maxWidth / CardLayout.WIDTH, maxHeight / CardLayout.HEIGHT));
        maximum = Math.max(0.01, maximum);
        double minimum = Math.min(CardLayout.MIN_SCALE, maximum);
        double delta = ((corner.left ? -dx : dx) * CardLayout.WIDTH
                + (corner.top ? -dy : dy) * CardLayout.HEIGHT)
                / (CardLayout.WIDTH * CardLayout.WIDTH + CardLayout.HEIGHT * CardLayout.HEIGHT);
        double scale = Math.clamp(start.scale() + delta, minimum, maximum);
        double width = CardLayout.WIDTH * scale, height = CardLayout.HEIGHT * scale;
        return new CardLayout(clampPosition(corner.left ? anchorX - width : anchorX, screenWidth - Math.ceil(width)),
                clampPosition(corner.top ? anchorY - height : anchorY, screenHeight - Math.ceil(height)), scale);
    }

    private static int clampPosition(double value, double available) {
        return (int) Math.round(Math.clamp(value, 0, Math.max(0, available)));
    }

    public boolean end() {
        boolean active = start != null;
        start = null;
        corner = null;
        return active;
    }
}
