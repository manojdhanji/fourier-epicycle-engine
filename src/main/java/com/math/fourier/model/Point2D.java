package com.math.fourier.model;

import java.io.Serial;
import java.io.Serializable;

public final class Point2D implements Serializable {

    @Serial
    private static final long serialVersionUID = 7853832059265922832L;

    private final double x;
    private final double y;

    public Point2D() {
        this(0.0d, 0.0d);
    }

    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Point2D add(double dx, double dy) {
        return new Point2D(this.x + dx, this.y + dy);
    }

    public Point2D add(Point2D other) {
        return new Point2D(this.x + other.x, this.y + other.y);
    }

    public Point2D subtract(Point2D other) {
        return new Point2D(this.x - other.x, this.y - other.y);
    }

    @Override
    public String toString() {
        return String.format("(%.4f, %.4f)", x, y);
    }
}
