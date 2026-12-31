package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MenuView extends DesktopWindowHost {

    public MenuView(MainApp app) {
        VBox homeContent = new VBox(14);
        homeContent.setAlignment(Pos.CENTER);
        homeContent.setPadding(new Insets(14));
        homeContent.setStyle("-fx-background-color: #1E293B;");

        Label logo = new Label("🐱");
        logo.setStyle("-fx-font-size: 46px; -fx-text-fill: #F8FAFC;");

        Label title = new Label("Cat Paint Studio");
        title.getStyleClass().add("app-title");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        Label subtitle = new Label(LanguageManager.t("menu_sub"));
        subtitle.getStyleClass().add("app-subtitle");
        subtitle.setStyle("-fx-font-size: 15px; -fx-text-fill: #CBD5E1;");

        Button btnDraw = new Button(LanguageManager.t("menu_draw"));
        btnDraw.setPrefWidth(260);
        btnDraw.getStyleClass().add("btn-primary");
        btnDraw.setOnAction(e -> app.showPaintView());

        Button btnWrite = new Button(LanguageManager.t("menu_write"));
        btnWrite.setPrefWidth(260);
        btnWrite.getStyleClass().add("btn-secondary");
        btnWrite.setOnAction(e -> app.showNotesView());

        Button btnSettings = new Button(LanguageManager.t("menu_settings"));
        btnSettings.setPrefWidth(260);
        btnSettings.getStyleClass().add("tool-btn");
        btnSettings.setOnAction(e -> app.showSettingsView());

        Button btnHelpWin = new Button(LanguageManager.t("help_title"));
        btnHelpWin.setPrefWidth(260);
        btnHelpWin.getStyleClass().add("tool-btn");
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
        btnMinimizeApp.setOnAction(e -> app.minimizeApp());

        Button btnExit = new Button(LanguageManager.t("menu_exit"));
        btnExit.getStyleClass().add("btn-exit-small");
        btnExit.setOnAction(e -> app.getPrimaryStage().close());

        windowActions.getChildren().addAll(btnMinimizeApp, btnExit);

        homeContent.getChildren().addAll(
                logo,
                title,
                subtitle,
                btnDraw,
                btnWrite,
                btnSettings,
                btnHelpWin,
                btnTutorialWin,
                windowActions
        );

        openWindow(
                "🏠 Cat Paint Studio",
                homeContent,
                480,
                580,
                () -> app.getPrimaryStage().close()
        );
    }
}