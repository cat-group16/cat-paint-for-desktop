package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.prefs.Preferences;

public class MenuView extends StackPane {

    public MenuView(MainApp app) {
        getStyleClass().add("menu-container");
        Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
        boolean xmasEnabled = prefs.getBoolean(SettingsView.KEY_XMAS_MODE, true);

        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(450);
        card.setMaxHeight(490);
        card.getStyleClass().add("menu-card");

        Label logo = new Label(xmasEnabled ? "🎄🐱🎁" : "🐱");
        logo.setStyle("-fx-font-size: 52px; -fx-text-fill: #F8FAFC;");

        Label title = new Label(xmasEnabled ? "Cat Paint Xmas Studio" : "Cat Paint Studio");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label(xmasEnabled ? "Buone Feste! Disegna o scrivi con magia 🎄🐾" : LanguageManager.t("menu_sub"));
        subtitle.getStyleClass().add("app-subtitle");

        Button btnPaint = new Button(LanguageManager.t("menu_draw"));
        btnPaint.setMaxWidth(Double.MAX_VALUE);
        btnPaint.getStyleClass().add("btn-primary");
        btnPaint.setOnAction(e -> app.showPaintView());

        Button btnNotes = new Button(LanguageManager.t("menu_write"));
        btnNotes.setMaxWidth(Double.MAX_VALUE);
        btnNotes.getStyleClass().add("btn-secondary");
        btnNotes.setOnAction(e -> app.showNotesView());

        Button btnSettings = new Button(LanguageManager.t("menu_settings"));
        btnSettings.setMaxWidth(Double.MAX_VALUE);
        btnSettings.getStyleClass().add("btn-secondary");
        btnSettings.setOnAction(e -> app.showSettingsView());

        Button btnExit = new Button(LanguageManager.t("menu_exit"));
        btnExit.setMaxWidth(Double.MAX_VALUE);
        btnExit.getStyleClass().add("btn-exit");
        btnExit.setOnAction(e -> {
            Platform.exit();
            System.exit(0);
        });

        card.getChildren().addAll(logo, title, subtitle, btnPaint, btnNotes, btnSettings, btnExit);
        getChildren().add(card);

        if (xmasEnabled) {
            getChildren().add(ChristmasDecorations.createSnowOverlay(1240, 760));
        }
    }
}
