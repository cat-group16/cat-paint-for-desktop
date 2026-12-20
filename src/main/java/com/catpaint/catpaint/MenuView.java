package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MenuView extends StackPane {

    public MenuView(MainApp app) {
        getStyleClass().add("menu-container");

        VBox card = new VBox(18);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(440);
        card.setMaxHeight(420);
        card.getStyleClass().add("menu-card");

        Label logo = new Label("🐱");
        logo.setStyle("-fx-font-size: 56px; -fx-text-fill: #F8FAFC;");

        Label title = new Label("Cat Paint Studio");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Disegna, importa immagini e crea con stile 🐾");
        subtitle.getStyleClass().add("app-subtitle");

        Button btnStart = new Button("🎨  Inizia a Disegnare");
        btnStart.setMaxWidth(Double.MAX_VALUE);
        btnStart.getStyleClass().add("btn-primary");
        btnStart.setOnAction(e -> app.showPaintView());

        Button btnSettings = new Button("⚙  Impostazioni");
        btnSettings.setMaxWidth(Double.MAX_VALUE);
        btnSettings.getStyleClass().add("btn-secondary");
        btnSettings.setOnAction(e -> app.showSettingsView());

        Button btnExit = new Button("✕  Esci");
        btnExit.setMaxWidth(Double.MAX_VALUE);
        btnExit.getStyleClass().add("btn-exit");
        btnExit.setOnAction(e -> {
            Platform.exit();
            System.exit(0);
        });

        card.getChildren().addAll(logo, title, subtitle, btnStart, btnSettings, btnExit);
        getChildren().add(card);
    }
}
