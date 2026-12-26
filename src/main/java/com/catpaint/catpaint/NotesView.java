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

        textArea = new TextArea();
        textArea.setPromptText("Inizia a scrivere qui il tuo testo...");
        textArea.setWrapText(true);
        textArea.getStyleClass().add("notes-area");
        textArea.setStyle("-fx-font-size: 16px;");

        BorderPane header = new BorderPane();
        header.getStyleClass().add("studio-header");

        Button btnMenu = new Button("← Menu");
        btnMenu.getStyleClass().add("tool-btn");
        btnMenu.setOnAction(e -> app.showMenuView());

        Label title = new Label("📝 Cat Notes Studio");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        HBox leftHeader = new HBox(12, btnMenu, title);
        leftHeader.setAlignment(Pos.CENTER_LEFT);

        Button btnOpen = new Button("📂 Apri .txt");
        btnOpen.getStyleClass().add("tool-btn");
        btnOpen.setOnAction(e -> openTextFile());

        Button btnSave = new Button("💾 Salva .txt");
        btnSave.getStyleClass().add("tool-btn");
        btnSave.setOnAction(e -> ImageSaver.saveText(app.getPrimaryStage(), textArea.getText()));

        Button btnClear = new Button("🗑 Pulisci");
        btnClear.getStyleClass().add("tool-btn");
        btnClear.setOnAction(e -> textArea.clear());

        ComboBox<String> fontSizeBox = new ComboBox<>();
        fontSizeBox.getItems().addAll("14px", "16px", "20px", "24px", "30px");
        fontSizeBox.setValue("16px");
        fontSizeBox.setOnAction(e -> textArea.setStyle("-fx-font-size: " + fontSizeBox.getValue() + ";"));

        Button btnExit = new Button("✕ Esci");
        btnExit.getStyleClass().add("btn-exit-small");
        btnExit.setOnAction(e -> confirmExit());

        HBox rightHeader = new HBox(10, fontSizeBox, btnOpen, btnSave, btnClear, btnExit);
        rightHeader.setAlignment(Pos.CENTER_RIGHT);

        header.setLeft(leftHeader);
        header.setRight(rightHeader);
        setTop(header);

        VBox editorWrapper = new VBox(textArea);
        VBox.setVgrow(textArea, Priority.ALWAYS);
        editorWrapper.setPadding(new Insets(20, 60, 12, 60));
        setCenter(editorWrapper);

        boolean catEnabled = prefs.getBoolean(SettingsView.KEY_CAT_LAYOUT, true);
        Label statusLabel = new Label((catEnabled ? "🐾 " : "") + "0 caratteri • 0 parole");
        statusLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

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
