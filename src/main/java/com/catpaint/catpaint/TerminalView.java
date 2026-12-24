package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.prefs.Preferences;

public class TerminalView extends BorderPane {

    private final MainApp app;
    private final TextArea outputArea;
    private final TextField inputField;
    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);

    public TerminalView(MainApp app) {
        this.app = app;
        getStyleClass().add("canvas-workspace");

        BorderPane header = new BorderPane();
        header.getStyleClass().add("studio-header");

        Button btnBack = new Button(LanguageManager.t("back_menu"));
        btnBack.getStyleClass().add("tool-btn");
        btnBack.setOnAction(e -> app.showMenuView());

        Label title = new Label(LanguageManager.t("term_title"));
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #38BDF8;");

        HBox leftHeader = new HBox(12, btnBack, title);
        leftHeader.setAlignment(Pos.CENTER_LEFT);
        header.setLeft(leftHeader);
        setTop(header);

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.setStyle("-fx-control-inner-background: #090D16; -fx-text-fill: #10B981; -fx-font-family: 'Consolas', monospace; -fx-font-size: 14px; -fx-background-radius: 12px;");
        outputArea.setText("Cat Paint Studio OS [v" + UpdateChecker.CURRENT_VERSION + "]\n" + LanguageManager.t("term_welcome") + "\n\n");

        Label prompt = new Label("cat@studio:~$");
        prompt.setStyle("-fx-text-fill: #38BDF8; -fx-font-family: 'Consolas', monospace; -fx-font-size: 14px; -fx-font-weight: bold;");

        inputField = new TextField();
        inputField.setPromptText(LanguageManager.t("term_prompt"));
        inputField.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-font-family: 'Consolas', monospace; -fx-font-size: 14px; -fx-background-radius: 8px;");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button btnRun = new Button(LanguageManager.t("term_run"));
        btnRun.getStyleClass().add("tool-btn-active");
        btnRun.setOnAction(e -> processCommand());
        inputField.setOnAction(e -> processCommand());

        HBox inputBar = new HBox(10, prompt, inputField, btnRun);
        inputBar.setAlignment(Pos.CENTER_LEFT);

        VBox centerBox = new VBox(12, outputArea, inputBar);
        VBox.setVgrow(outputArea, Priority.ALWAYS);
        centerBox.setPadding(new Insets(20, 40, 20, 40));
        setCenter(centerBox);
    }

    private void processCommand() {
        String raw = inputField.getText().trim();
        inputField.clear();
        if (raw.isEmpty()) return;

        outputArea.appendText("cat@studio:~$ " + raw + "\n");
        String[] parts = raw.split("\\s+");
        String cmd = parts[0].toLowerCase();

        switch (cmd) {
            case "help":
                outputArea.appendText(LanguageManager.t("term_help") + "\n\n");
                break;
            case "version":
                outputArea.appendText("Cat Paint Studio v" + UpdateChecker.CURRENT_VERSION + " • Java " + System.getProperty("java.version") + "\n\n");
                break;
            case "lang":
                if (parts.length > 1) {
                    LanguageManager.setLanguage(parts[1].toLowerCase());
                    app.showTerminalView();
                } else {
                    outputArea.appendText("lang <en|it|es|fr|de|pt|ja|ko>\n\n");
                }
                break;
            case "xmas":
                if (parts.length > 1 && ("on".equalsIgnoreCase(parts[1]) || "off".equalsIgnoreCase(parts[1]))) {
                    boolean active = "on".equalsIgnoreCase(parts[1]);
                    prefs.putBoolean(SettingsView.KEY_XMAS_MODE, active);
                    outputArea.appendText("Xmas: " + (active ? "ON" : "OFF") + "\n\n");
                } else {
                    outputArea.appendText("xmas <on|off>\n\n");
                }
                break;
            case "draw":
                app.showPaintView();
                break;
            case "notes":
                app.showNotesView();
                break;
            case "update":
                UpdateChecker.checkForUpdates(true);
                break;
            case "reset":
                LanguageManager.resetApp();
                app.showSetupView();
                break;
            case "clear":
                outputArea.clear();
                break;
            default:
                outputArea.appendText(LanguageManager.t("term_unknown") + " " + cmd + "\n\n");
        }
    }
}