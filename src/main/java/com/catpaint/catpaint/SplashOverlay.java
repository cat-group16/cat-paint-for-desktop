package com.catpaint.catpaint;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.InputStream;
import java.net.URL;

public class SplashOverlay {

    private final Stage splashStage;
    private final Label statusLabel;
    private final ProgressBar progressBar;
    private Timeline progressTimeline;

    public SplashOverlay(URL stylesheetUrl) {
        this(stylesheetUrl, "/splash-screen.jpg");
    }

    public SplashOverlay(URL stylesheetUrl, String imageResourcePath) {
        splashStage = new Stage(StageStyle.TRANSPARENT);

        double width = 640;
        double height = 360;

        StackPane root = new StackPane();
        root.setPrefSize(width, height);
        root.setMinSize(width, height);
        root.setMaxSize(width, height);
        root.getStyleClass().add("splash-frame");
        root.setStyle("-fx-background-color: #0F172A;");

        InputStream imgStream = getClass().getResourceAsStream(imageResourcePath);
        if (imgStream != null) {
            Image splashImage = new Image(imgStream);
            ImageView imageView = new ImageView(splashImage);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(false);
            root.getChildren().add(imageView);
        }

        statusLabel = new Label("Inizializzazione ambiente...");
        statusLabel.getStyleClass().add("splash-status");
        statusLabel.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 12px; -fx-font-weight: bold;");

        progressBar = new ProgressBar(0.0);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(10);
        progressBar.getStyleClass().add("splash-progress");

        VBox bottomOverlay = new VBox(6, statusLabel, progressBar);
        bottomOverlay.setAlignment(Pos.CENTER_LEFT);
        bottomOverlay.setFillWidth(true);
        bottomOverlay.setMaxWidth(Double.MAX_VALUE);
        bottomOverlay.setMaxHeight(Region.USE_PREF_SIZE);
        bottomOverlay.setPadding(new Insets(10, 24, 14, 24));
        bottomOverlay.setStyle("-fx-background-color: rgba(15, 23, 42, 0.85);");

        StackPane.setAlignment(bottomOverlay, Pos.BOTTOM_CENTER);
        root.getChildren().add(bottomOverlay);

        Scene scene = new Scene(root, width, height);
        scene.setFill(Color.TRANSPARENT);
        if (stylesheetUrl != null) {
            scene.getStylesheets().add(stylesheetUrl.toExternalForm());
        }

        splashStage.setScene(scene);
        splashStage.centerOnScreen();
    }

    public void show() {
        if (Platform.isFxApplicationThread()) {
            splashStage.show();
        } else {
            Platform.runLater(splashStage::show);
        }
    }

    public void updateProgress(String message, double progress) {
        double clamped = Math.max(0.0, Math.min(1.0, progress));
        Runnable updateAction = () -> {
            statusLabel.setText(message);
            if (progressTimeline != null) {
                progressTimeline.stop();
            }
            progressTimeline = new Timeline(
                    new KeyFrame(Duration.millis(180), new KeyValue(progressBar.progressProperty(), clamped))
            );
            progressTimeline.play();
        };

        if (Platform.isFxApplicationThread()) {
            updateAction.run();
        } else {
            Platform.runLater(updateAction);
        }
    }

    public void closeAndShow(Stage mainStage) {
        Runnable switchAction = () -> {
            if (progressTimeline != null) {
                progressTimeline.stop();
            }
            splashStage.close();
            if (mainStage != null) {
                mainStage.show();
                mainStage.centerOnScreen();
            }
        };

        if (Platform.isFxApplicationThread()) {
            switchAction.run();
        } else {
            Platform.runLater(switchAction);
        }
    }
}