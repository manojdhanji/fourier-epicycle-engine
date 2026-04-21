package com.math.fourier.model;

public final class DrawingContext {

    private static double centerX;
    private static double centerY;
    private static double scale;
    private static double zoom = 1.0;

    private DrawingContext() {
    }

    public static void set(double cx, double cy, double s) {
        centerX = cx;
        centerY = cy;
        scale = s;
    }

    public static double sx(double modelX) {
        return centerX + modelX * scale * zoom;
    }

    public static double sy(double modelY) {
        return centerY - modelY * scale * zoom; // Y flipped
    }

    public static double getCenterX() {
        return centerX;
    }

    public static double getCenterY() {
        return centerY;
    }

    public static double getScale() {
        return scale;
    }

    public static void setZoom(double z) {
        zoom = z;
    }

    public static double getZoom() {
        return zoom;
    }

}
