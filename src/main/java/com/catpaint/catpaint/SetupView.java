package com.catpaint.catpaint;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SetupView extends StackPane {

    public SetupView(MainApp app) {
        getStyleClass().add("menu-container");

        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(540);
        card.setMaxHeight(560);
        card.getStyleClass().add("menu-card");

        Label logo = new Label("🐱");
        logo.setStyle("-fx-font-size: 52px; -fx-text-fill: #F8FAFC;");

        Label title = new Label(LanguageManager.t("welcome_title"));
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        title.setMinWidth(460);
        title.setAlignment(Pos.CENTER);

        Label subtitle = new Label(LanguageManager.t("welcome_sub"));
        subtitle.getStyleClass().add("app-subtitle");

        ComboBox<String> langSelector = new ComboBox<>();
        langSelector.getItems().addAll("English", "Italiano", "Español", "Français", "Deutsch", "Português", "日本語", "한국어");
        langSelector.setValue(LanguageManager.getLanguageName(LanguageManager.getLanguage()));
        langSelector.setMaxWidth(280);
        langSelector.setStyle("-fx-font-size: 15px; -fx-padding: 6px;");

        Label userSetupLabel = new Label(LanguageManager.t("setup_user_label"));
        userSetupLabel.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 13px; -fx-font-weight: bold;");

        TextField userField = new TextField();
        userField.setPromptText(LanguageManager.t("users_new_prompt"));
        userField.setMaxWidth(280);

        PasswordField passField = new PasswordField();
        passField.setPromptText(LanguageManager.t("users_pass_prompt"));
        passField.setMaxWidth(280);

        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 13px; -fx-font-weight: bold;");

        Button btnContinue = new Button(LanguageManager.t("btn_continue"));
        btnContinue.setMaxWidth(280);
        btnContinue.getStyleClass().add("btn-primary");

        langSelector.setOnAction(e -> {
            LanguageManager.setLanguage(LanguageManager.getLanguageCode(langSelector.getValue()));
            title.setText(LanguageManager.t("welcome_title"));
            subtitle.setText(LanguageManager.t("welcome_sub"));
            userSetupLabel.setText(LanguageManager.t("setup_user_label"));
            userField.setPromptText(LanguageManager.t("users_new_prompt"));
            passField.setPromptText(LanguageManager.t("users_pass_prompt"));
            btnContinue.setText(LanguageManager.t("btn_continue"));
            errorLabel.setText("");
        });

        btnContinue.setOnAction(e -> {
            LanguageManager.setLanguage(LanguageManager.getLanguageCode(langSelector.getValue()));
            String username = userField.getText();
            String password = passField.getText();
            if (username == null || username.trim().isEmpty()) {
                errorLabel.setText(LanguageManager.t("setup_user_required"));
                userField.requestFocus();
                return;
            }
            if (!UserManager.addUser(username, password, true)) {
                errorLabel.setText(LanguageManager.t("users_invalid_err"));
                userField.requestFocus();
                return;
            }
            LanguageManager.completeFirstRun();
            app.showTutorialView();
        });

        card.getChildren().addAll(logo, title, subtitle, langSelector, userSetupLabel, userField, passField, errorLabel, btnContinue);
        getChildren().add(card);
    }
}