package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.prefs.Preferences;

public class NotesView extends BorderPane {

    private static final int MAX_TXT_CHARS = 1_000_000;

    private final MainApp app;
    private final TextArea textArea;
    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
    private boolean recoveryTriggered = false;

    public NotesView(MainApp app) {
        this.app = app;
        getStyleClass().add("canvas-workspace");
        setStyle("-fx-background-color: #0B1120;");

        textArea = new TextArea();
        textArea.setPromptText("Inizia a scrivere qui il tuo testo...");
        textArea.setWrapText(true);
        textArea.getStyleClass().add("notes-area");
        textArea.setStyle(
                "-fx-control-inner-background: #0F172A;" +
                        "-fx-text-fill: #F8FAFC;" +
                        "-fx-prompt-text-fill: #94A3B8;" +
                        "-fx-font-size: 16px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.10);" +
                        "-fx-border-radius: 12px;"
        );

        BorderPane header = new BorderPane();
        header.getStyleClass().add("studio-header");
        header.setStyle(
                "-fx-background-color: #1E293B;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.08);" +
                        "-fx-border-width: 0 0 1 0;"
        );

        Button btnMenu = new Button("← Menu");
        btnMenu.getStyleClass().add("tool-btn");
        btnMenu.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 12px; -fx-background-radius: 12px;");
        btnMenu.setOnAction(e -> app.showMenuView());

        Label title = new Label("📝 Cat Notes Studio");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        HBox leftHeader = new HBox(12, btnMenu, title);
        leftHeader.setAlignment(Pos.CENTER_LEFT);

        Button btnOpen = new Button("📂 Apri .txt");
        btnOpen.getStyleClass().add("tool-btn");
        btnOpen.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 12px; -fx-background-radius: 12px;");
        btnOpen.setOnAction(e -> openTextFile());

        Button btnSave = new Button("💾 Salva .txt");
        btnSave.getStyleClass().add("tool-btn");
        btnSave.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 12px; -fx-background-radius: 12px;");
        btnSave.setOnAction(e -> ImageSaver.saveText(app.getPrimaryStage(), textArea.getText()));

        Button btnClear = new Button("🗑 Pulisci");
        btnClear.getStyleClass().add("tool-btn");
        btnClear.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 12px; -fx-background-radius: 12px;");
        btnClear.setOnAction(e -> textArea.clear());

        ComboBox<String> fontSizeBox = new ComboBox<>();
        fontSizeBox.getItems().addAll("14px", "16px", "20px", "24px", "30px");
        fontSizeBox.setValue("16px");
        fontSizeBox.setOnAction(e -> textArea.setStyle(
                "-fx-control-inner-background: #0F172A;" +
                        "-fx-text-fill: #F8FAFC;" +
                        "-fx-prompt-text-fill: #94A3B8;" +
                        "-fx-font-size: " + fontSizeBox.getValue() + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.10);" +
                        "-fx-border-radius: 12px;"
        ));

        Button btnExit = new Button("✕ Esci");
        btnExit.getStyleClass().add("btn-exit-small");
        btnExit.setStyle("-fx-background-color: rgba(239, 68, 68, 0.22); -fx-text-fill: #FCA5A5; -fx-border-color: rgba(239, 68, 68, 0.45); -fx-border-radius: 10px; -fx-background-radius: 10px;");
        btnExit.setOnAction(e -> confirmExit());

        HBox rightHeader = new HBox(10, fontSizeBox, btnOpen, btnSave, btnClear, btnExit);
        rightHeader.setAlignment(Pos.CENTER_RIGHT);

        header.setLeft(leftHeader);
        header.setRight(rightHeader);
        setTop(header);

        VBox editorWrapper = new VBox(textArea);
        editorWrapper.setStyle("-fx-background-color: #0B1120;");
        VBox.setVgrow(textArea, Priority.ALWAYS);
        editorWrapper.setPadding(new Insets(20, 60, 12, 60));
        setCenter(editorWrapper);

        boolean catEnabled = prefs.getBoolean(SettingsView.KEY_CAT_LAYOUT, true);
        Label statusLabel = new Label((catEnabled ? "🐾 " : "") + "0 caratteri • 0 parole");
        statusLabel.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");

        textArea.textProperty().addListener((obs, oldText, newText) -> {
            if (recoveryTriggered || newText == null) return;
            int chars = newText.length();
            if (chars >= MAX_TXT_CHARS) {
                triggerTxtRecovery();
                return;
            }
            int words = newText.trim().isEmpty() ? 0 : newText.trim().split("\\s+").length;
            statusLabel.setText((catEnabled ? "🐾 " : "") + chars + " caratteri • " + words + " parole");
        });

        HBox statusBar = new HBox(statusLabel);
        statusBar.setStyle("-fx-background-color: #0B1120;");
        statusBar.setAlignment(Pos.CENTER);
        statusBar.setPadding(new Insets(4, 0, 10, 0));
        setBottom(statusBar);
    }

    private void triggerTxtRecovery() {
        recoveryTriggered = true;
        textArea.clear();
        Platform.runLater(() -> app.showRecoveryView(LanguageManager.t("rec_reason_txt_limit")));
    }

    private void openTextFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Apri file di testo");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File di testo (*.txt)", "*.txt"));
        File file = fileChooser.showOpenDialog(app.getPrimaryStage());
        if (file != null) {
            try {
                byte[] bytes = Files.readAllBytes(file.toPath());
                String content = new String(bytes, StandardCharsets.UTF_8);
                if (content.length() >= MAX_TXT_CHARS) {
                    triggerTxtRecovery();
                    return;
                }
                textArea.setText(content);
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Errore apertura file: " + ex.getMessage()).showAndWait();
            }
        }
    }

    private void confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Eventuali modifiche non salvate andranno perse.");
        alert.setTitle("Uscita");
        alert.setHeaderText("Vuoi uscire da Cat Paint Studio?");
        alert.showAndWait().ifPresent(r -> { if (r == ButtonType.OK) { Platform.exit(); System.exit(0); } });
    }
}