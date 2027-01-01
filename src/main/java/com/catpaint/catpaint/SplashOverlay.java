package com.catpaint.catpaint;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.net.URL;

public class SplashOverlay {

    private final Stage splashStage;
    private final Label statusLabel;
    private final ProgressBar progressBar;
    private Timeline progressTimeline;

    public SplashOverlay(URL stylesheetUrl) {
        this(stylesheetUrl, "Cat Paint Studio", "JavaFX Dark Edition", "CPS");
    }

    public SplashOverlay(URL stylesheetUrl, String appName, String editionText, String badgeCode) {
        splashStage = new Stage(StageStyle.TRANSPARENT);

        Label badgeLabel = new Label(badgeCode);
        badgeLabel.getStyleClass().add("splash-badge-text");

        StackPane badgeBox = new StackPane(badgeLabel);
        badgeBox.getStyleClass().add("splash-badge");

        Label titleLabel = new Label(appName);
        titleLabel.getStyleClass().add("splash-title");

        Label subtitleLabel = new Label(editionText);
        subtitleLabel.getStyleClass().add("splash-subtitle");

        VBox titleBox = new VBox(2, titleLabel, subtitleLabel);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(14, badgeBox, titleBox);
        header.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Inizializzazione ambiente...");
        statusLabel.getStyleClass().add("splash-status");

        progressBar = new ProgressBar(0.0);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.getStyleClass().add("splash-progress");

        VBox bottomBox = new VBox(0, statusLabel, progressBar);

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setBottom(bottomBox);
        root.getStyleClass().add("splash-frame");

        Scene scene = new Scene(root, 450, 175);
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