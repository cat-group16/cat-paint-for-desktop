package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MenuView extends DesktopWindowHost {

    private static final String DARK_BTN_STYLE =
            "-fx-background-color: #0F172A;" +
                    "-fx-text-fill: #F8FAFC;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: 600;" +
                    "-fx-padding: 10px 14px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-border-color: rgba(255, 255, 255, 0.12);" +
                    "-fx-border-radius: 12px;" +
                    "-fx-cursor: hand;";

    private static final String SECONDARY_BTN_STYLE =
            "-fx-background-color: #334155;" +
                    "-fx-text-fill: #F8FAFC;" +
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 12px 24px;" +
                    "-fx-background-radius: 14px;" +
                    "-fx-border-color: rgba(255, 255, 255, 0.12);" +
                    "-fx-border-radius: 14px;" +
                    "-fx-cursor: hand;";

    private static final String PRIMARY_BTN_STYLE =
            "-fx-background-color: linear-gradient(to right, #F43F5E, #EC4899);" +
                    "-fx-text-fill: #FFFFFF;" +
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 12px 24px;" +
                    "-fx-background-radius: 14px;" +
                    "-fx-cursor: hand;";

    private static final String EXIT_BTN_STYLE =
            "-fx-background-color: rgba(239, 68, 68, 0.22);" +
                    "-fx-text-fill: #FCA5A5;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 10px 14px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-border-color: rgba(239, 68, 68, 0.45);" +
                    "-fx-border-radius: 12px;" +
                    "-fx-cursor: hand;";

    public MenuView(MainApp app) {
        VBox homeContent = new VBox(11);
        homeContent.setAlignment(Pos.CENTER);
        homeContent.setPadding(new Insets(14));
        homeContent.setStyle("-fx-background-color: #1E293B;");

        Label logo = new Label("🐱");
        logo.setStyle("-fx-font-size: 44px; -fx-text-fill: #F8FAFC;");

        Label title = new Label("Cat Paint Studio");
        title.getStyleClass().add("app-title");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        Label subtitle = new Label(LanguageManager.t("menu_sub"));
        subtitle.getStyleClass().add("app-subtitle");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #CBD5E1;");

        Button btnDraw = new Button(LanguageManager.t("menu_draw"));
        btnDraw.setPrefWidth(260);
        btnDraw.getStyleClass().add("btn-primary");
        btnDraw.setStyle(PRIMARY_BTN_STYLE);
        btnDraw.setOnAction(e -> app.showPaintView());

        Button btnWrite = new Button(LanguageManager.t("menu_write"));
        btnWrite.setPrefWidth(260);
        btnWrite.getStyleClass().add("btn-secondary");
        btnWrite.setStyle(SECONDARY_BTN_STYLE);
        btnWrite.setOnAction(e -> app.showNotesView());

        Button btnSettings = new Button(LanguageManager.t("menu_settings"));
        btnSettings.setPrefWidth(260);
        btnSettings.getStyleClass().add("tool-btn");
        btnSettings.setStyle(DARK_BTN_STYLE);
        btnSettings.setOnAction(e -> app.showSettingsView());

        String loginLabelText = LanguageManager.t("menu_login");
        if ("menu_login".equals(loginLabelText)) {
            loginLabelText = "🔐  Accedi / Login";
        }
        Button btnLogin = new Button(loginLabelText);
        btnLogin.setPrefWidth(260);
        btnLogin.getStyleClass().add("tool-btn");
        btnLogin.setStyle(DARK_BTN_STYLE);
        btnLogin.setOnAction(e -> app.showLoginView());

        Button btnHelpWin = new Button(LanguageManager.t("help_title"));
        btnHelpWin.setPrefWidth(260);
        btnHelpWin.getStyleClass().add("tool-btn");
        btnHelpWin.setStyle(DARK_BTN_STYLE);
        btnHelpWin.setOnAction(e -> openWindow(
                LanguageManager.t("help_title"),
                new HelpView(app),
                700,
                540,
                null
        ));

        Button btnTutorialWin = new Button("🐱 " + LanguageManager.t("help_open_tutorial"));
        btnTutorialWin.setPrefWidth(260);
        btnTutorialWin.getStyleClass().add("tool-btn");
        btnTutorialWin.setStyle(DARK_BTN_STYLE);
        btnTutorialWin.setOnAction(e -> openWindow(
                LanguageManager.t("help_open_tutorial"),
                new TutorialView(app),
                620,
                560,
                null
        ));

        HBox windowActions = new HBox(10);
        windowActions.setAlignment(Pos.CENTER);

        Button btnMinimizeApp = new Button(LanguageManager.t("btn_minimize"));
        btnMinimizeApp.getStyleClass().add("tool-btn");
        btnMinimizeApp.setStyle(DARK_BTN_STYLE);
        btnMinimizeApp.setOnAction(e -> app.minimizeApp());

        Button btnExit = new Button(LanguageManager.t("menu_exit"));
        btnExit.getStyleClass().add("btn-exit-small");
        btnExit.setStyle(EXIT_BTN_STYLE);
        btnExit.setOnAction(e -> app.getPrimaryStage().close());

        windowActions.getChildren().addAll(btnMinimizeApp, btnExit);

        homeContent.getChildren().addAll(
                logo,
                title,
                subtitle,
                btnDraw,
                btnWrite,
                btnSettings,
                btnLogin,
                btnHelpWin,
                btnTutorialWin,
                windowActions
        );

        openWindow(
                "🏠 Cat Paint Studio",
                homeContent,
                480,
                610,
                () -> app.getPrimaryStage().close()
        );

        attachStartMenu(app);
    }
}