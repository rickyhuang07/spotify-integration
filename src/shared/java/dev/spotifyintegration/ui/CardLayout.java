package dev.spotifyintegration.ui;

/** Pure layout math shared by drawing, dragging and hit testing. */
public record CardLayout(int x, int y, double scale) {
    public static final int WIDTH = 280;
    public static final int HEIGHT = 92;
    public static final double MIN_SCALE = 0.5;
    public static final double MAX_SCALE = 3.0;

    public double width() { return WIDTH * scale; }
    public double height() { return HEIGHT * scale; }
    public double right() { return x + width(); }
    public double bottom() { return y + height(); }

    public static CardLayout at(int screenWidth, int screenHeight, double x, double y, double requestedScale) {
        double scale = Math.min(requestedScale, Math.min(screenWidth / (double) WIDTH, screenHeight / (double) HEIGHT));
        scale = Math.max(0.01, scale);
        int freeX = Math.max(0, screenWidth - (int) Math.ceil(WIDTH * scale));
        int freeY = Math.max(0, screenHeight - (int) Math.ceil(HEIGHT * scale));
        return new CardLayout((int) Math.round(freeX * Math.clamp(x, 0, 1)),
                (int) Math.round(freeY * Math.clamp(y, 0, 1)), scale);
    }

    public double localX(double mouseX) { return (mouseX - x) / scale; }
    public double localY(double mouseY) { return (mouseY - y) / scale; }
    public boolean contains(double mouseX, double mouseY) {
        double px = localX(mouseX), py = localY(mouseY);
        return px >= 0 && px < WIDTH && py >= 0 && py < HEIGHT;
    }

    public static double normalized(double position, double available) {
        return available <= 0 ? 0 : Math.clamp(position / available, 0, 1);
    }

    public static String time(long milliseconds) {
        long seconds = Math.max(0, milliseconds) / 1000;
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }
}
