package com.math.fourier;

import com.math.fourier.utils.Constants;
import com.math.fourier.model.DrawingContext;
import com.math.fourier.model.Vector;
import com.math.fourier.service.DrawingService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.io.Serial;
import java.util.List;

public class FourierJFrame extends JFrame {

    @Serial
    private static final long serialVersionUID = -7361610486148305576L;
    private final DrawingService drawingService;
    private final List<Vector> vectors;
    private GraphPanel graphPanel;
    private boolean paused = false;
    private boolean started = false;

    public FourierJFrame(DrawingService drawingService, List<Vector> vectors) {
        super("Fourier Series Demo");
        this.drawingService = drawingService;
        this.vectors = vectors;
        initUi();
        startAnimationLoop();
    }

    // -------------------------------------------------------
    // UI setup
    // -------------------------------------------------------
    private void initUi() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });

        setBounds(625, 0, 625 + Constants.X_LENGTH, Constants.Y_LENGTH);
        setSize(Constants.X_LENGTH, Constants.Y_LENGTH);

        graphPanel = new GraphPanel();
        graphPanel.addMouseMotionListener(new MouseMotionListenerImpl());

        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());
        contentPane.add(graphPanel, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.setLayout(new FlowLayout(FlowLayout.CENTER));

        // --- New Start Button
        JButton startButton = new JButton("Start");
        startButton.addActionListener(e -> {
            started = true;
            startButton.setEnabled(false);
        });
        controls.add(startButton);

        JButton pauseButton = new JButton("Pause");
        pauseButton.addActionListener(e -> togglePause(pauseButton));
        controls.add(pauseButton);

        // --- NEW ZOOM BUTTONS ---
        JButton zoomInButton = new JButton("Zoom +");
        zoomInButton.addActionListener(e -> {
            DrawingContext.setZoom(DrawingContext.getZoom() * 1.1);
            graphPanel.resetTrace();   // clear old trace
            graphPanel.repaint();
        });
        controls.add(zoomInButton);

        JButton zoomOutButton = new JButton("Zoom -");
        zoomOutButton.addActionListener(e -> {
            DrawingContext.setZoom(DrawingContext.getZoom() / 1.1);
            graphPanel.resetTrace();   // clear old trace
            graphPanel.repaint();
        });
        controls.add(zoomOutButton);
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> {
            dispose();
            System.exit(0);
        });
        controls.add(closeButton);
        // Add the panel to SOUTH
        contentPane.add(controls, BorderLayout.SOUTH);

        JFrame.setDefaultLookAndFeelDecorated(true);
        setVisible(true);
        setResizable(false);
    }

    // -------------------------------------------------------
    // Animation loop (the heart of the fix)
    // -------------------------------------------------------
    private void startAnimationLoop() {
        new Timer(16, e -> {
            if (started && !paused) {
                for (int i = 0; i < Constants.STEPS_PER_FRAME; i++) {
                    for (Vector v : vectors) {
                        v.rotate();
                    }
                }
            }
            graphPanel.repaint();
        }).start();
    }


    private void togglePause(JButton button) {
        paused = !paused;
        button.setText(paused ? "Resume" : "Pause");
    }

    public void resetTrace() {
        graphPanel.resetTrace();
    }

    // -------------------------------------------------------
    // Mouse tooltip
    // -------------------------------------------------------
    class MouseMotionListenerImpl implements MouseMotionListener {
        public void mouseDragged(MouseEvent e) {
            mouseMoved(e);
        }

        public void mouseMoved(MouseEvent e) {
            double modelX = (e.getX() - DrawingContext.getCenterX()) / DrawingContext.getScale();
            double modelY = (DrawingContext.getCenterY() - e.getY()) / DrawingContext.getScale();
            graphPanel.setToolTipText(String.format("(%.2f, %.2f)", modelX, modelY));

        }
    }

    // -------------------------------------------------------
    // Dedicated drawing panel
    // -------------------------------------------------------
    class GraphPanel extends JPanel {

        @Serial
        private static final long serialVersionUID = 7023493634750411809L;
        private BufferedImage traceBuffer;
        private Graphics2D traceG;

        private double lastSX, lastSY;

        public GraphPanel() {
            super();
            initTraceBuffer();
        }

        private void initTraceBuffer() {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            if (traceBuffer == null || traceBuffer.getWidth() != w || traceBuffer.getHeight() != h) {
                traceBuffer = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                traceG = traceBuffer.createGraphics();
                traceG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                lastSX = lastSY = Double.NaN;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            int w = getWidth();
            int h = getHeight();

            // ---------------------------------------------------------
            // Initialize trace buffer if needed
            // ---------------------------------------------------------
            initTraceBuffer();


            // ---------------------------------------------------------
            // 3. FADE the existing trace buffer slightly
            // ---------------------------------------------------------
            traceG.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
            traceG.setColor(new Color(255, 255, 255, 1));
            traceG.fillRect(0, 0, w, h);
            traceG.setComposite(AlphaComposite.SrcOver);

            // ---------------------------------------------------------
            // 4. Compute dynamic panel size and scaling
            // ---------------------------------------------------------
            double centerX = w / 2.0;
            double centerY = h / 2.0;

            double maxRadius = 0;
            for (Vector v : vectors) {
                maxRadius += v.getLength();
            }

            double scale = 0.4 * Math.min(w, h) / maxRadius;
            DrawingContext.set(centerX, centerY, scale);

            // ---------------------------------------------------------
            // 5. DRAW the trace buffer first (under everything else)
            // ---------------------------------------------------------
            g2.drawImage(traceBuffer, 0, 0, null);

            // ---------------------------------------------------------
            // Draw full-screen model-space grid
            // ---------------------------------------------------------
            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1f));

            double modelMinX = -(centerX / scale);
            double modelMaxX = +(centerX / scale);
            double modelMinY = -(centerY / scale);
            double modelMaxY = +(centerY / scale);

            double gridStep = maxRadius / 10.0;
            if (gridStep < 0.5) gridStep = 0.5;

            for (double x = Math.floor(modelMinX / gridStep) * gridStep; x <= modelMaxX; x += gridStep) {
                double sx = DrawingContext.sx(x);
                g2.draw(new Line2D.Double(sx, 0, sx, h));
            }

            for (double y = Math.floor(modelMinY / gridStep) * gridStep; y <= modelMaxY; y += gridStep) {
                double sy = DrawingContext.sy(y);
                g2.draw(new Line2D.Double(0, sy, w, sy));
            }

            // ---------------------------------------------------------
            // Draw axes
            // ---------------------------------------------------------
            g2.setColor(Color.GRAY);
            g2.setStroke(new BasicStroke(2f));

            double sy0 = DrawingContext.sy(0);
            g2.draw(new Line2D.Double(0, sy0, w, sy0));

            double sx0 = DrawingContext.sx(0);
            g2.draw(new Line2D.Double(sx0, 0, sx0, h));
            if (started) {
                // ---------------------------------------------------------
                // Draw vectors (this updates their head positions)
                // ---------------------------------------------------------
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));

                for (Vector v : vectors) {
                    drawingService.draw(v, g2, this);
                }

                // ---------------------------------------------------------
                // 6. DRAW NEW TRACE SEGMENT onto the buffer
                // ---------------------------------------------------------
                // The tip of the LAST vector is the current trace point
                Vector last = vectors.get(vectors.size() - 1);
                double modelX = last.getHead().getX();
                double modelY = last.getHead().getY();

                double sx = DrawingContext.sx(modelX);
                double sy = DrawingContext.sy(modelY);

                if (!Double.isNaN(lastSX)) {
                    traceG.setColor(Color.RED);
                    traceG.setStroke(new BasicStroke(2f));
                    traceG.drawLine((int) lastSX, (int) lastSY, (int) sx, (int) sy);
                }

                lastSX = sx;
                lastSY = sy;
            }
        }

        public void resetTrace() {
            if (traceBuffer != null) {
                Graphics2D g = traceBuffer.createGraphics();
                g.setComposite(AlphaComposite.Clear);
                g.fillRect(0, 0, traceBuffer.getWidth(), traceBuffer.getHeight());
                g.dispose();
            }
            lastSX = lastSY = Double.NaN;
        }
    }
}
