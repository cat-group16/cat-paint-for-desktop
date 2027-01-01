package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class SetupView extends DesktopWindowHost {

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

    public SetupView(MainApp app) {
        VBox content = new VBox(14);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(18));
        content.setStyle("-fx-background-color: #1E293B;");

        Label logo = new Label("🐱");
        logo.setStyle("-fx-font-size: 48px; -fx-text-fill: #F8FAFC;");

        Label title = new Label(LanguageManager.t("welcome_title"));
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);

        Label subtitle = new Label(LanguageManager.t("welcome_sub"));
        subtitle.getStyleClass().add("app-subtitle");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #CBD5E1;");

        ComboBox<String> langSelector = new ComboBox<>();
        langSelector.getItems().addAll("English", "Italiano", "Español", "Français", "Deutsch", "Português", "日本語", "한국어");
        langSelector.setValue(LanguageManager.getLanguageName(LanguageManager.getLanguage()));
        langSelector.setPrefWidth(290);
        langSelector.setStyle("-fx-font-size: 14px;");
        styleDarkComboBox(langSelector);

        Label userSetupLabel = new Label(LanguageManager.t("setup_user_label"));
        userSetupLabel.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 13px; -fx-font-weight: bold;");

        TextField userField = new TextField();
        userField.setPromptText(LanguageManager.t("users_new_prompt"));
        userField.setPrefWidth(290);
        userField.setStyle(DARK_INPUT_STYLE);

        PasswordField passField = new PasswordField();
        passField.setPromptText(LanguageManager.t("users_pass_prompt"));
        passField.setPrefWidth(290);
        passField.setStyle(DARK_INPUT_STYLE);

        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 13px; -fx-font-weight: bold;");

        Button btnContinue = new Button(LanguageManager.t("btn_continue"));
        btnContinue.setPrefWidth(290);
        btnContinue.getStyleClass().add("btn-primary");
        btnContinue.setStyle(PRIMARY_BTN_STYLE);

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

        content.getChildren().addAll(
                logo,
                title,
                subtitle,
                langSelector,
                userSetupLabel,
                userField,
                passField,
                errorLabel,
                btnContinue
        );

        openWindow(
                "🐱 Setup - Cat Paint Studio",
                content,
                480,
                550,
                () -> app.getPrimaryStage().close()
        );
    }

    private <T> void styleDarkComboBox(ComboBox<T> combo) {
        combo.setStyle(
                "-fx-background-color: #0F172A;" +
                        "-fx-mark-color: #F8FAFC;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                        "-fx-border-radius: 10px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-font-size: 14px;"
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