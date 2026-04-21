package com.math.fourier.model;

import com.math.fourier.utils.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class Vector implements
        Serializable, Observer, Observable, Rotatable, Drawable {

    @Serial
    private static final long serialVersionUID = 6624090426831431120L;

    private static final Polygon ARROW_HEAD = new Polygon();

    static {
        // Tip at origin, base to the left, pointing along +X
        ARROW_HEAD.addPoint(0, 0);    // tip
        ARROW_HEAD.addPoint(-8, -4);  // base lower
        ARROW_HEAD.addPoint(-8, 4);   // base upper
    }

    private final double length;
    private double angle;              // degrees
    private final double rotationalSpeed;    // degrees per second
    private Point2D head;
    private Point2D tail;

    private Optional<Observer> optObserver = Optional.empty();
    private final Set<Line2D.Double> dots = new HashSet<>();

    private long lastTime = System.nanoTime();

    public Vector(double length, double angle,
                  double rotationalSpeed, Optional<Vector> parent) {
        if (length < 0)
            throw new IllegalArgumentException("Vector length must be non-negative");

        this.length = length;
        this.rotationalSpeed = rotationalSpeed;
        setAngle(angle);

        if (parent.isPresent()) {
            Vector p = parent.get();
            this.tail = p.getHead();
            p.addObserver(this);
        } else {
            this.tail = new Point2D(0, 0);
        }

        updateHead();
    }

    // -----------------------------
    // Basic getters/setters
    // -----------------------------
    public double getLength() {
        return length;
    }

    public double getAngle() {
        return angle;
    }

    public double getRotationalSpeed() {
        return rotationalSpeed;
    }

    public Point2D getHead() {
        return head;
    }

    public Point2D getTail() {
        return tail;
    }

    private void setAngle(double angle) {
        angle = angle % Constants.DEGREES_PER_ROTATION;
        if (angle < 0) angle += Constants.DEGREES_PER_ROTATION;
        this.angle = angle;
    }

    private void updateHead() {
        double x = tail.getX();
        double y = tail.getY();

        this.head = new Point2D(
                length * Math.cos(angle * Constants.DEG_TO_RAD) + x,
                length * Math.sin(angle * Constants.DEG_TO_RAD) + y
        );
    }

    // -----------------------------
    // Rotation
    // -----------------------------
    @Override
    public void rotate() {
        long now = System.nanoTime();
        double dt = (now - lastTime) / 1_000_000_000.0; // seconds
        lastTime = now;

        if (rotationalSpeed != 0) {
            double delta = rotationalSpeed * dt; // degrees
            setAngle(angle + delta);
            updateHead();
        }

        notifyObserver();
    }


    // -----------------------------
    // Observer pattern
    // -----------------------------
    @Override
    public void update(Point2D newTail) {
        this.tail = newTail;
        updateHead();
    }

    @Override
    public void addObserver(Observer observer) {
        this.optObserver = Optional.ofNullable(observer);
    }

    @Override
    public void notifyObserver() {
        optObserver.ifPresent(obs -> obs.update(this.head));
    }

    // -----------------------------
    // Drawing
    // -----------------------------
    @Override
    public void draw(Graphics2D g2d, JComponent component) {

        // 1. Model coordinates
        double hx = head.getX();
        double hy = head.getY();
        double txm = tail.getX();
        double tym = tail.getY();

        // 2. Model → Screen using DrawingContext
        double sxHead = DrawingContext.sx(hx);
        double syHead = DrawingContext.sy(hy);
        double sxTail = DrawingContext.sx(txm);
        double syTail = DrawingContext.sy(tym);

        // 3. Draw vector line
        Line2D.Double line = new Line2D.Double(sxTail, syTail, sxHead, syHead);
        g2d.draw(line);

        // 4. Compute angle in screen space
        double theta = Math.atan2(syHead - syTail, sxHead - sxTail);

        // 5. Draw arrowhead at HEAD
        AffineTransform old = g2d.getTransform();
        AffineTransform tx = new AffineTransform(old);

        tx.translate(sxHead, syHead);
        tx.rotate(theta);

        g2d.setTransform(tx);
        g2d.fill(ARROW_HEAD);
        g2d.setTransform(old);

        // 6. Root vector draws dots
        if (optObserver.isEmpty()) {
            g2d.setColor(Color.RED);
            dots.add(new Line2D.Double(sxHead, syHead, sxHead, syHead));
            for (Line2D.Double dot : dots)
                g2d.draw(dot);
            g2d.setColor(Color.BLACK);
        }
    }

    @Override
    public String toString() {
        return String.format(
                "Vector[len=%.2f, angle=%.2f rad, rot=%.2f deg/s, head=(%.2f, %.2f), tail=(%.2f, %.2f)]",
                length,
                Math.toRadians(angle),
                rotationalSpeed,
                head.getX(), head.getY(),
                tail.getX(), tail.getY()
        );
    }

}
