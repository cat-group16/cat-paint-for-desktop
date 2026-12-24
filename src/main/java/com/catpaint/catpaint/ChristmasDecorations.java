package com.catpaint.catpaint;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Random;

public class ChristmasDecorations {

    public static Pane createSnowOverlay(double width, double height) {
        Pane snowLayer = new Pane();
        snowLayer.setMouseTransparent(true);

        Canvas canvas = new Canvas(width, height);
        canvas.widthProperty().bind(snowLayer.widthProperty());
        canvas.heightProperty().bind(snowLayer.heightProperty());
        snowLayer.getChildren().add(canvas);

        int count = 65;
        double[] x = new double[count];
        double[] y = new double[count];
        double[] radius = new double[count];
        double[] speed = new double[count];
        Random rand = new Random();

        for (int i = 0; i < count; i++) {
            x[i] = rand.nextDouble() * width;
            y[i] = rand.nextDouble() * height;
            radius[i] = 2 + rand.nextDouble() * 3.5;
            speed[i] = 0.6 + rand.nextDouble() * 1.4;
        }

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double w = canvas.getWidth();
                double h = canvas.getHeight();
                if (w <= 0 || h <= 0) return;

                GraphicsContext gc = canvas.getGraphicsContext2D();
                gc.clearRect(0, 0, w, h);
                gc.setFill(Color.rgb(255, 255, 255, 0.75));

                for (int i = 0; i < count; i++) {
                    y[i] += speed[i];
                    x[i] += Math.sin(y[i] * 0.02) * 0.5;
                    if (y[i] > h) {
                        y[i] = -5;
                        x[i] = rand.nextDouble() * w;
                    }
                    gc.fillOval(x[i], y[i], radius[i], radius[i]);
                }
            }
        };
        timer.start();
        return snowLayer;
    }

    public static HBox createChristmasLightsBar() {
        HBox lights = new HBox(26);
        lights.setAlignment(Pos.CENTER);
        lights.setMouseTransparent(true);
        lights.setStyle("-fx-padding: 4 0 2 0;");

        Color[] colors = {
                Color.web("#EF4444"),
                Color.web("#10B981"),
                Color.web("#F59E0B"),
                Color.web("#38BDF8"),
                Color.web("#EC4899")
        };

        for (int i = 0; i < 24; i++) {
            Circle bulb = new Circle(5, colors[i % colors.length]);
            bulb.setStyle("-fx-effect: dropshadow(gaussian, rgba(255, 255, 255, 0.8), 10, 0.4, 0, 0);");
            lights.getChildren().add(bulb);
        }
        return lights;
    }
}
