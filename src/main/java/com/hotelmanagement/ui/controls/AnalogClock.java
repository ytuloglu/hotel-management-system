package com.hotelmanagement.ui.controls;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.time.ZoneId;
import java.time.ZonedDateTime;

public class AnalogClock extends VBox {
    private static final double SIZE = 140;

    private final Canvas canvas;
    private final ZoneId zoneId;
    private final Timeline timeline;

    public AnalogClock(String city, ZoneId zoneId) {
        this.zoneId = zoneId;
        this.canvas = new Canvas(SIZE, SIZE);

        Label label = new Label(city);
        label.getStyleClass().add("clock-city");

        setAlignment(Pos.CENTER);
        setSpacing(6);
        getChildren().addAll(canvas, label);

        drawClock();

        this.timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> drawClock()));
        this.timeline.setCycleCount(Timeline.INDEFINITE);
        this.timeline.play();
    }

    private void drawClock() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, SIZE, SIZE);

        double center = SIZE / 2.0;
        double radius = SIZE * 0.45;

        gc.setFill(Color.web("#f2f2f2"));
        gc.fillOval(center - radius, center - radius, radius * 2, radius * 2);
        gc.setStroke(Color.web("#333333"));
        gc.setLineWidth(2);
        gc.strokeOval(center - radius, center - radius, radius * 2, radius * 2);

        gc.setStroke(Color.web("#555555"));
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30 - 90);
            double inner = radius * 0.8;
            double outer = radius * 0.95;
            double x1 = center + inner * Math.cos(angle);
            double y1 = center + inner * Math.sin(angle);
            double x2 = center + outer * Math.cos(angle);
            double y2 = center + outer * Math.sin(angle);
            gc.setLineWidth(2);
            gc.strokeLine(x1, y1, x2, y2);
        }

        ZonedDateTime now = ZonedDateTime.now(zoneId);
        double hour = now.getHour() % 12 + now.getMinute() / 60.0;
        double minute = now.getMinute() + now.getSecond() / 60.0;
        double second = now.getSecond();

        drawHand(gc, center, radius * 0.5, hour * 30 - 90, 4, Color.web("#222222"));
        drawHand(gc, center, radius * 0.7, minute * 6 - 90, 3, Color.web("#222222"));
        drawHand(gc, center, radius * 0.8, second * 6 - 90, 1.5, Color.web("#d1495b"));

        gc.setFill(Color.web("#333333"));
        gc.fillOval(center - 4, center - 4, 8, 8);
    }

    private void drawHand(GraphicsContext gc, double center, double length, double angleDeg, double width, Color color) {
        double angle = Math.toRadians(angleDeg);
        double x = center + length * Math.cos(angle);
        double y = center + length * Math.sin(angle);
        gc.setStroke(color);
        gc.setLineWidth(width);
        gc.strokeLine(center, center, x, y);
    }
}
