package com.math.fourier.service;

import com.math.fourier.model.FourierCoefficient;
import com.math.fourier.model.Vector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class FourierVectorBuilder {

    public static List<Vector> buildVectors(List<FourierCoefficient> coefficients) {

        // Sort by frequency: 0, 1, -1, 2, -2, ...
        coefficients.sort(Comparator.comparingInt(c -> Math.abs(c.n)));

        List<Vector> vectors = new ArrayList<>();
        Vector previous = null;

        for (FourierCoefficient c : coefficients) {

            double length = Math.sqrt(c.re * c.re + c.im * c.im);
            double angleDeg = Math.toDegrees(Math.atan2(c.im, c.re));
            double omega = c.n; // base frequency = 1

            Vector v = new Vector(length, angleDeg, omega, Optional.ofNullable(previous));
            vectors.add(v);

            previous = v;
        }

        return vectors;
    }
}
