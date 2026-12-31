package com.catpaint.catpaint;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.util.Duration;

import java.util.prefs.Preferences;

public class TutorialView extends VBox {

    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
    private int step = 0;
    private boolean excited = false;

    private final String[][] stepKeys = {
            {"tut_s1_bubble", "tut_s1_title", "tut_s1_body"},
            {"tut_s2_bubble", "tut_s2_title", "tut_s2_body"},
            {"tut_s3_bubble", "tut_s3_title", "tut_s3_body"},
            {"tut_s4_bubble", "tut_s4_title", "tut_s4_body"},
            {"tut_s5_bubble", "tut_s5_title", "tut_s5_body"}
    };

    public TutorialView(MainApp app) {
        setSpacing(12);
        setPadding(new Insets(12));
        setAlignment(Pos.CENTER);

        boolean xmasEnabled = prefs.getBoolean(SettingsView.KEY_XMAS_MODE, true);

        Label speechBubble = new Label();
        speechBubble.getStyleClass().add("tutorial-bubble");

        KittenAvatar kitten = new KittenAvatar(xmasEnabled);
        kitten.setOnMouseClicked((MouseEvent e) -> {
            excited = true;
            speechBubble.setText(LanguageManager.t("tut_cat_pet"));
            kitten.redraw(step, excited);

            Timeline resetExcited = new Timeline(new KeyFrame(Duration.millis(900), ev -> {
                excited = false;
                speechBubble.setText(LanguageManager.t(stepKeys[step][0]));
                kitten.redraw(step, false);
            }));
            resetExcited.play();
        });

        Label titleLabel = new Label();
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        Label bodyLabel = new Label();
        bodyLabel.setWrapText(true);
        bodyLabel.setAlignment(Pos.CENTER);
        bodyLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #CBD5E1; -fx-text-alignment: center;");

        Label progressLabel = new Label();
        progressLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");

        Button btnSkip = new Button();
        btnSkip.getStyleClass().add("tool-btn");
        btnSkip.setOnAction(e -> app.showMenuView());

        Button btnPrev = new Button();
        btnPrev.getStyleClass().add("tool-btn");

        Button btnNext = new Button();
        btnNext.getStyleClass().add("btn-primary");

        HBox nav = new HBox(10, btnSkip, btnPrev, btnNext);
        nav.setAlignment(Pos.CENTER);

        Runnable updateUI = () -> {
            excited = false;
            btnSkip.setText(LanguageManager.t("tut_skip"));
            btnPrev.setText(LanguageManager.t("tut_prev"));
            speechBubble.setText(LanguageManager.t(stepKeys[step][0]));
            titleLabel.setText(LanguageManager.t(stepKeys[step][1]));
            bodyLabel.setText(LanguageManager.t(stepKeys[step][2]));
            progressLabel.setText(String.format(LanguageManager.t("tut_progress"), step + 1, stepKeys.length));
            btnPrev.setDisable(step == 0);
            btnNext.setText(step == stepKeys.length - 1 ? LanguageManager.t("tut_start") : LanguageManager.t("tut_next"));
            kitten.redraw(step, false);
        };

        btnPrev.setOnAction(e -> {
            if (step > 0) {
                step--;
                updateUI.run();
            }
        });

        btnNext.setOnAction(e -> {
            if (step < stepKeys.length - 1) {
                step++;
                updateUI.run();
            } else {
                app.showMenuView();
            }
        });

        updateUI.run();
        getChildren().addAll(speechBubble, kitten, titleLabel, bodyLabel, progressLabel, nav);
    }

    private static class KittenAvatar extends Canvas {

        private final boolean xmas;

        KittenAvatar(boolean xmas) {
            super(150, 130);
            this.xmas = xmas;
            setStyle("-fx-cursor: hand;");
        }

        void redraw(int stepIndex, boolean isExcited) {
            GraphicsContext gc = getGraphicsContext2D();
            gc.clearRect(0, 0, getWidth(), getHeight());

            gc.setFill(Color.web("#F59E0B"));
            gc.fillPolygon(new double[]{28, 42, 58}, new double[]{56, 16, 46}, 3);
            gc.fillPolygon(new double[]{92, 108, 122}, new double[]{46, 16, 56}, 3);

            gc.setFill(Color.web("#FBCFE8"));
            gc.fillPolygon(new double[]{34, 43, 53}, new double[]{52, 25, 46}, 3);
            gc.fillPolygon(new double[]{97, 107, 116}, new double[]{46, 25, 52}, 3);

            gc.setFill(Color.web("#FBBF24"));
            gc.fillOval(25, 34, 100, 82);

            gc.setFill(Color.rgb(244, 114, 182, 0.45));
            gc.fillOval(34, 74, 18, 11);
            gc.fillOval(98, 74, 18, 11);

            gc.setStroke(Color.web("#0F172A"));
            gc.setLineWidth(3);
            if (isExcited || stepIndex == 3) {
                gc.strokeArc(43, 60, 18, 14, 0, 180, ArcType.OPEN);
                gc.strokeArc(89, 60, 18, 14, 0, 180, ArcType.OPEN);
            } else {
                gc.setFill(Color.web("#0F172A"));
                gc.fillOval(46, 60, 12, 14);
                gc.fillOval(92, 60, 12, 14);
                gc.setFill(Color.WHITE);
                gc.fillOval(49, 62, 4, 4);
                gc.fillOval(95, 62, 4, 4);
            }

            gc.setFill(Color.web("#FB7185"));
            gc.fillPolygon(new double[]{70, 80, 75}, new double[]{74, 74, 81}, 3);

            gc.setStroke(Color.web("#0F172A"));
            gc.setLineWidth(2.5);
            gc.strokeArc(63, 79, 12, 10, 180, 180, ArcType.OPEN);
            gc.strokeArc(75, 79, 12, 10, 180, 180, ArcType.OPEN);

            gc.setLineWidth(2);
            gc.strokeLine(16, 72, 34, 75);
            gc.strokeLine(16, 82, 34, 81);
            gc.strokeLine(116, 75, 134, 72);
            gc.strokeLine(116, 81, 134, 82);

            if (xmas) {
                gc.setFill(Color.web("#EF4444"));
                gc.fillPolygon(new double[]{45, 75, 98}, new double[]{38, 8, 36}, 3);
                gc.setFill(Color.WHITE);
                gc.fillRoundRect(42, 33, 66, 10, 8, 8);
                gc.fillOval(70, 3, 12, 12);
            }
        }
    }
}