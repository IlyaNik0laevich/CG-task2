package com.cgvsu.rasterization;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

public class Rasterization {
    private static final int STEPS_PER_INTERVAL = 200;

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

    public static void drawCurve(GraphicsContext graphics, List<Point2D> points) {
        if (points.size() < 2) {
            return;
        }

        Point2D first = points.get(0);
        graphics.beginPath();
        graphics.moveTo(first.getX(), first.getY());

        // Целый счётчик шага позволяет точно попадать в t = 1, 2, 3, ...
        int steps = (points.size() - 1) * STEPS_PER_INTERVAL;
        for (int step = 1; step <= steps; step++) {
            double t = (double) step / STEPS_PER_INTERVAL;
            Point2D current = pointAt(points, t);
            graphics.lineTo(current.getX(), current.getY());
        }
        graphics.stroke();
    }
}
