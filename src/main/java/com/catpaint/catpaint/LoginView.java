package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.prefs.Preferences;

public class LoginView extends StackPane {

    public LoginView(MainApp app) {
        getStyleClass().add("menu-container");
        Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
        boolean xmasEnabled = prefs.getBoolean(SettingsView.KEY_XMAS_MODE, true);

        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(520);
        card.setMaxHeight(500);
        card.setPadding(new Insets(30));
        card.getStyleClass().add("menu-card");

        Label logo = new Label("🔐");
        logo.setStyle("-fx-font-size: 46px; -fx-text-fill: #F8FAFC;");

        Label title = new Label("Cat Paint Studio");
        title.getStyleClass().add("app-title");
        title.setMinWidth(440);
        title.setAlignment(Pos.CENTER);

        Label subtitle = new Label(LanguageManager.t("login_sub_protected"));
        subtitle.getStyleClass().add("app-subtitle");

        ComboBox<String> userCombo = new ComboBox<>();
        userCombo.getItems().addAll(UserManager.getUsers());
        String activeUser = UserManager.getActiveUser();
        if (!activeUser.isEmpty()) {
            userCombo.setValue(activeUser);
        } else if (!userCombo.getItems().isEmpty()) {
            userCombo.setValue(userCombo.getItems().get(0));
        }
        userCombo.setMaxWidth(Double.MAX_VALUE);

        PasswordField passField = new PasswordField();
        passField.setPromptText(LanguageManager.t("login_pass_prompt"));
        passField.setMaxWidth(Double.MAX_VALUE);

        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 13px; -fx-font-weight: bold;");

        Runnable updatePassVisibility = () -> {
            String selected = userCombo.getValue();
            boolean enabled = UserManager.isUserEnabled(selected);
            boolean protectedUser = UserManager.hasPassword(selected);

            passField.setVisible(enabled && protectedUser);
            passField.setManaged(enabled && protectedUser);
            passField.clear();
            errorLabel.setText("");

            if (!enabled) {
                subtitle.setText(LanguageManager.t("login_sub_disabled"));
            } else if (protectedUser) {
                subtitle.setText(LanguageManager.t("login_sub_protected"));
            } else {
                subtitle.setText(LanguageManager.t("login_sub_open"));
            }
        };

        userCombo.setOnAction(e -> updatePassVisibility.run());
        updatePassVisibility.run();

        Runnable tryLogin = () -> {
            String selectedUser = userCombo.getValue();
            if (selectedUser == null) return;

            if (!UserManager.isUserEnabled(selectedUser)) {
                errorLabel.setText(LanguageManager.t("login_user_disabled"));
                return;
            }

            if (UserManager.checkPassword(selectedUser, passField.getText())) {
                UserManager.setActiveUser(selectedUser);
                app.showMenuView();
            } else {
                errorLabel.setText(LanguageManager.t("login_wrong_pass"));
                passField.clear();
                passField.requestFocus();
            }
        };

        passField.setOnAction(e -> tryLogin.run());

        Button btnLogin = new Button(LanguageManager.t("login_btn"));
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.getStyleClass().add("btn-primary");
        btnLogin.setOnAction(e -> tryLogin.run());

        Button btnRecovery = new Button(LanguageManager.t("login_forgot_btn"));
        btnRecovery.setStyle("-fx-background-color: transparent; -fx-text-fill: #94A3B8; -fx-cursor: hand; -fx-font-size: 12px;");
        btnRecovery.setOnAction(e -> app.showRecoveryView(LanguageManager.t("rec_reason_login")));

        Button btnExit = new Button(LanguageManager.t("menu_exit"));
        btnExit.setMaxWidth(Double.MAX_VALUE);
        btnExit.getStyleClass().add("btn-exit");
        btnExit.setOnAction(e -> {
            Platform.exit();
            System.exit(0);
        });

        HBox bottomLinks = new HBox(btnRecovery);
        bottomLinks.setAlignment(Pos.CENTER);

        card.getChildren().addAll(logo, title, subtitle, userCombo, passField, errorLabel, btnLogin, bottomLinks, btnExit);
        getChildren().add(card);

        if (xmasEnabled) {
            getChildren().add(ChristmasDecorations.createSnowOverlay(1240, 760));
        }

        Platform.runLater(() -> {
            if (passField.isVisible()) {
                passField.requestFocus();
            }
        });
    }
}
