package com.cgvsu.rasterization;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;

import java.util.List;

public class Rasterization {

    // Параметр каждой исходной точки равен её индексу: t_i = i.
    public static Point2D pointAt(List<Point2D> points, double t) {
        if (points.isEmpty()) {
            throw new IllegalArgumentException("Нужна хотя бы одна точка");
        }

        double x = 0;
        double y = 0;
        for (int i = 0; i < points.size(); i++) {
            // Считаем базисный полином L_i(t).
            double basis = 1;
            for (int j = 0; j < points.size(); j++) {
                if (j != i) {
                    basis *= (t - j) / (i - j);
                }
            }

            // Один и тот же L_i(t) используется для обеих координат.
            Point2D point = points.get(i);
            x += point.getX() * basis;
            y += point.getY() * basis;
        }
        return new Point2D(x, y);
    }

    public static void drawRectangle(
            final GraphicsContext graphicsContext,
            final int x, final int y,
            final int width, final int height,
            final Color color)
    {
        final PixelWriter pixelWriter = graphicsContext.getPixelWriter();

        for (int row = y; row < y + height; ++row)
            for (int col = x; col < x + width; ++col)
                pixelWriter.setColor(col, row, color);
    }
}
