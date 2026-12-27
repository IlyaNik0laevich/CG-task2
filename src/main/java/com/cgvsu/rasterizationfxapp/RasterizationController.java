package com.cgvsu.rasterizationfxapp;

import com.cgvsu.rasterization.Rasterization;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class RasterizationController {
    private static final double POINT_RADIUS = 5;
    private static final double PICK_RADIUS = 10;
    private static final Color CURVE_COLOR = Color.web("#245CD6");
    private static final Color POINT_COLOR = Color.web("#D84A24");
    private static final Color TEXT_COLOR = Color.web("#192A48");

    private final List<Point2D> points = new ArrayList<>();
    private int draggedIndex = -1;

    @FXML private Pane drawingArea;
    @FXML private Canvas canvas;
    @FXML private Label pointCount;
    @FXML private Button undoButton;
    @FXML private Button clearButton;

    @FXML
    private void initialize() {
        canvas.widthProperty().bind(drawingArea.widthProperty());
        canvas.heightProperty().bind(drawingArea.heightProperty());
        canvas.widthProperty().addListener((obs, oldWidth, width) -> redraw());
        canvas.heightProperty().addListener((obs, oldHeight, height) -> redraw());

        canvas.setOnMousePressed(this::handlePress);
        canvas.setOnMouseDragged(this::handleDrag);
        canvas.setOnMouseReleased(event -> draggedIndex = -1);
        redraw();
    }

    private void handlePress(MouseEvent event) {
        Point2D cursor = new Point2D(event.getX(), event.getY());
        int index = findPoint(cursor);
        if (event.getButton() == MouseButton.PRIMARY) {
            if (index == -1) {
                points.add(cursor);
                index = points.size() - 1;
            }
            draggedIndex = index;
        } else if (event.getButton() == MouseButton.SECONDARY && index != -1) {
            points.remove(index);
            draggedIndex = -1;
        }
        redraw();
    }

    private int findPoint(Point2D cursor) {
        int nearest = -1;
        double minDistance = PICK_RADIUS;
        for (int i = 0; i < points.size(); i++) {
            double distance = cursor.distance(points.get(i));
            if (distance <= minDistance) {
                nearest = i;
                minDistance = distance;
            }
        }
        return nearest;
    }

    private void handleDrag(MouseEvent event) {
        if (draggedIndex == -1 || !event.isPrimaryButtonDown()) {
            return;
        }
        double x = Math.max(0, Math.min(event.getX(), canvas.getWidth() - 1));
        double y = Math.max(0, Math.min(event.getY(), canvas.getHeight() - 1));
        points.set(draggedIndex, new Point2D(x, y));
        redraw();
    }

    @FXML
    private void removeLast() {
        if (!points.isEmpty()) {
            points.remove(points.size() - 1);
            draggedIndex = -1;
            redraw();
        }
    }

    @FXML
    private void clearPoints() {
        points.clear();
        draggedIndex = -1;
        redraw();
    }

    private void redraw() {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        graphics.setStroke(CURVE_COLOR);
        graphics.setLineWidth(2.5);
        Rasterization.drawCurve(graphics, points);

        // Рисуем узлы поверх линии, чтобы их было удобно находить мышью.
        graphics.setStroke(Color.WHITE);
        graphics.setLineWidth(3);
        for (int i = 0; i < points.size(); i++) {
            double x = points.get(i).getX();
            double y = points.get(i).getY();
            graphics.setFill(Color.WHITE);
            graphics.fillOval(x - 7, y - 7, 14, 14);
            graphics.setFill(POINT_COLOR);
            graphics.fillOval(x - POINT_RADIUS, y - POINT_RADIUS, 2 * POINT_RADIUS, 2 * POINT_RADIUS);
            graphics.setFill(TEXT_COLOR);
            double labelX = x + 54 < canvas.getWidth() ? x + 9 : x - 49;
            double labelY = y < 22 ? y + 20 : y - 9;
            graphics.strokeText("t = " + i, labelX, labelY);
            graphics.fillText("t = " + i, labelX, labelY);
        }

        pointCount.setText("Точек  " + points.size());
        undoButton.setDisable(points.isEmpty());
        clearButton.setDisable(points.isEmpty());
    }
}
