package com.cgvsu.rasterization;

import javafx.geometry.Point2D;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.cgvsu.rasterization.Rasterization.pointAt;
import static org.junit.jupiter.api.Assertions.*;

class RasterizationTest {
    private static final double EPS = 1e-9;

    @Test
    void emptyListHasNoCurvePoint() {
        assertThrows(IllegalArgumentException.class, () -> pointAt(List.of(), 0));
    }

    @Test
    void singlePointIsConstant() {
        Point2D point = new Point2D(38, 42);
        assertEquals(point, pointAt(List.of(point), 0.3));
    }

    @Test
    void twoPointsGiveStraightLine() {
        List<Point2D> points = List.of(new Point2D(80, 60), new Point2D(20, 100));
        assertEquals(new Point2D(65, 70), pointAt(points, 0.25));
    }

    @Test
    void curveVisitsEveryNodeInClickOrder() {
        List<Point2D> points = List.of(new Point2D(20, 50), new Point2D(60, 80),
                new Point2D(20, 10), new Point2D(5, 0), new Point2D(20, 50));
        for (int i = 0; i < points.size(); i++) {
            assertEquals(points.get(i), pointAt(points, i));
        }
    }

    @Test
    void sameXCanHaveDifferentY() {
        List<Point2D> points = List.of(new Point2D(100, 100),
                new Point2D(300, 200), new Point2D(100, 300));
        for (int step = 0; step <= 200; step++) {
            double t = step / 100.0;
            Point2D p = pointAt(points, t);
            assertEquals(100 + 400 * t - 200 * t * t, p.getX(), EPS);
            assertEquals(100 + 100 * t, p.getY(), EPS);
        }
    }

    @Test
    void fourPointsReproduceCubicBetweenNodes() {
        List<Point2D> points = List.of(new Point2D(0, 0), new Point2D(1, 1),
                new Point2D(2, 8), new Point2D(3, 27));
        Point2D p = pointAt(points, 1.5);
        assertEquals(1.5, p.getX(), EPS);
        assertEquals(3.375, p.getY(), EPS);
    }
}
