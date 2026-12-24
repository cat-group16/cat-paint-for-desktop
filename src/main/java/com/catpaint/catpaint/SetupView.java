package com.catpaint.catpaint;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SetupView extends StackPane {

    public SetupView(MainApp app) {
        getStyleClass().add("menu-container");

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(480);
        card.setMaxHeight(420);
        card.getStyleClass().add("menu-card");

        Label logo = new Label("🐱");
        logo.setStyle("-fx-font-size: 56px; -fx-text-fill: #F8FAFC;");

        Label title = new Label(LanguageManager.t("welcome_title"));
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        title.setWrapText(true);

        Label subtitle = new Label(LanguageManager.t("welcome_sub"));
        subtitle.getStyleClass().add("app-subtitle");

        ComboBox<String> langSelector = new ComboBox<>();
        langSelector.getItems().addAll("English", "Italiano", "Español", "Français");
        langSelector.setValue("English");
        langSelector.setMaxWidth(260);
        langSelector.setStyle("-fx-font-size: 15px; -fx-padding: 6px;");

        Button btnContinue = new Button(LanguageManager.t("btn_continue"));
        btnContinue.setMaxWidth(260);
        btnContinue.getStyleClass().add("btn-primary");

        langSelector.setOnAction(e -> {
            String selected = langSelector.getValue();
            if ("Italiano".equals(selected)) LanguageManager.setLanguage("it");
            else if ("Español".equals(selected)) LanguageManager.setLanguage("es");
            else if ("Français".equals(selected)) LanguageManager.setLanguage("fr");
            else LanguageManager.setLanguage("en");

            title.setText(LanguageManager.t("welcome_title"));
            subtitle.setText(LanguageManager.t("welcome_sub"));
            btnContinue.setText(LanguageManager.t("btn_continue"));
        });

        btnContinue.setOnAction(e -> {
            LanguageManager.completeFirstRun();
            app.showMenuView();
        });

        card.getChildren().addAll(logo, title, subtitle, langSelector, btnContinue);
        getChildren().add(card);
    }
}
