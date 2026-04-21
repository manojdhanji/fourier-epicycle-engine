package com.math.fourier;

import com.math.fourier.io.FourierCoefficientLoader;
import com.math.fourier.model.FourierCoefficient;
import com.math.fourier.model.Vector;
import com.math.fourier.service.DrawingService;
import com.math.fourier.service.FourierVectorBuilder;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class FourierApplication {

    private static List<Vector> createRandomVectors() {
        // Build vector chain
        List<Vector> vectors = new ArrayList<>();
        Random rnd = new Random();
        Vector previous = null;

        for (int i = 0; i < 20; i++) {
            boolean clockwise = rnd.nextBoolean();
            double rotation = rnd.nextDouble() * 200;  // much better
            double angle = rnd.nextDouble() * 360.0;

            Vector v = new Vector(
                    0.5 + rnd.nextDouble() * 5.0,   // lengths 0.5–5.5
                    clockwise ? -angle : angle,
                    clockwise ? -rotation : rotation,
                    Optional.ofNullable(previous)
            );

            vectors.add(v);
            previous = v;
        }
        return vectors;
    }

    public static void main(String[] args) {
/*
		File jsonFile = null;
		if (args.length > 0) {
			// User provided an external JSON file
			jsonFile = new File(args[0]);
			if (!jsonFile.exists()) {
				System.err.println("File not found: " + args[0]);
				System.exit(1);
			}
		}
		List<FourierCoefficient> coeffs;
		try {
			if (jsonFile != null) {
				// Load external file
				coeffs = FourierCoefficientLoader.loadFromJson(jsonFile);
			} else {
				// Load default resource from classpath
				coeffs = FourierCoefficientLoader.loadFromResource("coeffs.json");
			}
		} catch (IOException e) {
			throw new RuntimeException("Failed to load Fourier coefficients", e);
		}
		List<Vector> vectors = FourierVectorBuilder.buildVectors(coeffs);
		System.out.println(vectors);
*/
        boolean demoMode = Boolean.getBoolean("demo");

        File jsonFile = null;

        if (!demoMode && args.length > 0) {
            jsonFile = new File(args[0]);
            if (!jsonFile.exists()) {
                System.err.println("File not found: " + args[0]);
                System.exit(1);
            }
        }

        List<Vector> vectors;

        if (demoMode) {
            vectors = createRandomVectors();
        } else {
            List<FourierCoefficient> coeffs;
            try {
                if (jsonFile != null) {
                    coeffs = FourierCoefficientLoader.loadFromJson(jsonFile);
                } else {
                    coeffs = FourierCoefficientLoader.loadFromResource("heart_64.json");
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to load Fourier coefficients", e);
            }

            vectors = FourierVectorBuilder.buildVectors(coeffs);
        }


        // Launch Swing UI on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            DrawingService drawingService = new DrawingService();
            FourierJFrame frame = new FourierJFrame(drawingService, vectors);
            frame.setVisible(true);

            // Reset the trace so the buffer starts clean
            frame.resetTrace();
        });
    }
}
