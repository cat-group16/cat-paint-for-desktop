package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LoginView extends DesktopWindowHost {

    private static final String DARK_INPUT_STYLE =
            "-fx-background-color: #0F172A;" +
                    "-fx-text-fill: #F8FAFC;" +
                    "-fx-prompt-text-fill: #94A3B8;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                    "-fx-border-radius: 10px;" +
                    "-fx-padding: 8px 12px;";

    private static final String PRIMARY_BTN_STYLE =
            "-fx-background-color: linear-gradient(to right, #F43F5E, #EC4899);" +
                    "-fx-text-fill: #FFFFFF;" +
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 11px 20px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-cursor: hand;";

    private static final String EXIT_BTN_STYLE =
            "-fx-background-color: rgba(239, 68, 68, 0.24);" +
                    "-fx-text-fill: #FCA5A5;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 10px 16px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-border-color: rgba(239, 68, 68, 0.50);" +
                    "-fx-border-radius: 12px;" +
                    "-fx-cursor: hand;";

    public LoginView(MainApp app) {
        VBox content = new VBox(14);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(18));
        content.setStyle("-fx-background-color: #1E293B;");

        Label logo = new Label("🔐");
        logo.setStyle("-fx-font-size: 44px; -fx-text-fill: #F8FAFC;");

        Label title = new Label("Cat Paint Studio");
        title.getStyleClass().add("app-title");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        title.setAlignment(Pos.CENTER);

        Label subtitle = new Label(LanguageManager.t("login_sub_protected"));
        subtitle.getStyleClass().add("app-subtitle");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #CBD5E1;");

        ComboBox<String> userCombo = new ComboBox<>();
        userCombo.getItems().addAll(UserManager.getUsers());
        String activeUser = UserManager.getActiveUser();
        if (!activeUser.isEmpty()) {
            userCombo.setValue(activeUser);
        } else if (!userCombo.getItems().isEmpty()) {
            userCombo.setValue(userCombo.getItems().get(0));
        }
        userCombo.setMaxWidth(320);
        styleDarkComboBox(userCombo);

        PasswordField passField = new PasswordField();
        passField.setPromptText(LanguageManager.t("login_pass_prompt"));
        passField.setMaxWidth(320);
        passField.setStyle(DARK_INPUT_STYLE);

        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 13px; -fx-font-weight: bold;");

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
        btnLogin.setPrefWidth(320);
        btnLogin.getStyleClass().add("btn-primary");
        btnLogin.setStyle(PRIMARY_BTN_STYLE);
        btnLogin.setOnAction(e -> tryLogin.run());

        Button btnRecovery = new Button(LanguageManager.t("login_forgot_btn"));
        btnRecovery.setStyle("-fx-background-color: transparent; -fx-text-fill: #38BDF8; -fx-cursor: hand; -fx-font-size: 12px; -fx-underline: true;");
        btnRecovery.setOnAction(e -> app.showRecoveryView(LanguageManager.t("rec_reason_login")));

        Button btnExit = new Button(LanguageManager.t("menu_exit"));
        btnExit.setPrefWidth(320);
        btnExit.getStyleClass().add("btn-exit");
        btnExit.setStyle(EXIT_BTN_STYLE);
        btnExit.setOnAction(e -> {
            Platform.exit();
            System.exit(0);
        });

        HBox bottomLinks = new HBox(btnRecovery);
        bottomLinks.setAlignment(Pos.CENTER);

        content.getChildren().addAll(logo, title, subtitle, userCombo, passField, errorLabel, btnLogin, bottomLinks, btnExit);

        openWindow(
                "🔐 Login - Cat Paint Studio",
                content,
                460,
                520,
                () -> {
                    Platform.exit();
                    System.exit(0);
                }
        );

        Platform.runLater(() -> {
            if (passField.isVisible()) {
                passField.requestFocus();
            }
        });
    }

    private <T> void styleDarkComboBox(ComboBox<T> combo) {
        combo.setStyle(
                "-fx-background-color: #0F172A;" +
                        "-fx-mark-color: #F8FAFC;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                        "-fx-border-radius: 10px;" +
                        "-fx-background-radius: 10px;"
        );
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setStyle("-fx-text-fill: #F8FAFC; -fx-background-color: transparent;");
            }
        });
        combo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setStyle("-fx-text-fill: #F8FAFC; -fx-background-color: #0F172A;");
            }
        });
    }
}