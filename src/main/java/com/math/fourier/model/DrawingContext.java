package com.math.fourier.model;

public final class DrawingContext {

    private static double centerX;
    private static double centerY;
    private static double scale;

    private DrawingContext() {
    }

    public static void set(double cx, double cy, double s) {
        centerX = cx;
        centerY = cy;
        scale = s;
    }

    public static double sx(double modelX) {
        return centerX + modelX * scale;
    }

    public static double sy(double modelY) {
        return centerY - modelY * scale; // Y flipped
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

}
