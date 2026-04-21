package com.math.fourier.service;

import com.math.fourier.model.Drawable;

import javax.swing.*;
import java.awt.*;


public class DrawingService {

    public void draw(Drawable drawable, Graphics2D graphics, JComponent component) {
        drawable.draw(graphics, component);
    }
}
