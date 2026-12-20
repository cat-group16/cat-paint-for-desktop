package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.prefs.Preferences;

public class PaintView extends BorderPane {

    private final MainApp app;
    private final DrawingCanvas drawingCanvas;
    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
    private final Button btnBrush;
    private final Button btnEraser;
    private final Circle brushPreviewCircle;
    private Color selectedColor = Color.web("#0F172A");

    public PaintView(MainApp app) {
        this.app = app;
        getStyleClass().add("canvas-workspace");

        drawingCanvas = new DrawingCanvas(800, 540);

        BorderPane header = new BorderPane();
        header.getStyleClass().add("studio-header");

        HBox leftHeader = new HBox(12);
        leftHeader.setAlignment(Pos.CENTER_LEFT);
        Button btnMenu = createHeaderButton("← Menu", e -> app.showMenuView());
        Label studioTitle = new Label("🐱 Cat Paint Studio");
        studioTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        leftHeader.getChildren().addAll(btnMenu, studioTitle);

        HBox rightHeader = new HBox(10);
        rightHeader.setAlignment(Pos.CENTER_RIGHT);

        Button btnUndo = createHeaderButton("↩ Annulla", e -> drawingCanvas.undo());
        Button btnClear = createHeaderButton("🗑 Pulisci", e -> drawingCanvas.clearCanvas());

        MenuButton btnSave = new MenuButton("💾 Esporta");
        btnSave.getStyleClass().add("export-menu-btn");
        btnSave.setMinWidth(Region.USE_PREF_SIZE);
        MenuItem savePng = new MenuItem("Salva come PNG");
        savePng.setOnAction(e -> FileManager.saveDrawing(app.getPrimaryStage(), drawingCanvas, "png"));
        MenuItem saveJpg = new MenuItem("Salva come JPG");
        saveJpg.setOnAction(e -> FileManager.saveDrawing(app.getPrimaryStage(), drawingCanvas, "jpg"));
        MenuItem savePdf = new MenuItem("Esporta come PDF");
        savePdf.setOnAction(e -> FileManager.exportAsPdf(app.getPrimaryStage(), drawingCanvas));
        btnSave.getItems().addAll(savePng, saveJpg, savePdf);

        Button btnSettings = createHeaderButton("⚙", e -> app.showSettingsView());
        btnSettings.setTooltip(new Tooltip("Impostazioni"));

        rightHeader.getChildren().addAll(btnUndo, btnClear, btnSave, btnSettings);

        header.setLeft(leftHeader);
        header.setRight(rightHeader);
        setTop(header);

        VBox leftDock = new VBox(10);
        leftDock.setPrefWidth(160);
        leftDock.getStyleClass().add("studio-dock");

        Label toolsHeader = new Label("STRUMENTI");
        toolsHeader.getStyleClass().add("panel-section-title");

        btnBrush = createDockButton("🖌 Pennello", e -> activateBrush());
        btnEraser = createDockButton("⌫ Gomma", e -> activateEraser());
        Button btnText = createDockButton("T  Testo", e -> showTextDialog());

        Label importHeader = new Label("INSERISCI");
        importHeader.getStyleClass().add("panel-section-title");
        VBox.setMargin(importHeader, new Insets(10, 0, 0, 0));

        Button btnImage = createDockButton("🖼 Immagine", e -> FileManager.loadImage(app.getPrimaryStage(), drawingCanvas));
        Button btnPdf = createDockButton("📄 Pagina PDF", e -> FileManager.loadPdf(app.getPrimaryStage(), drawingCanvas));

        Region dockSpacer = new Region();
        VBox.setVgrow(dockSpacer, Priority.ALWAYS);

        Button btnExit = new Button("✕  Esci");
        btnExit.getStyleClass().add("btn-exit-small");
        btnExit.setMaxWidth(Double.MAX_VALUE);
        btnExit.setOnAction(e -> confirmExit());

        leftDock.getChildren().addAll(toolsHeader, btnBrush, btnEraser, btnText, importHeader, btnImage, btnPdf, dockSpacer, btnExit);
        VBox leftWrapper = new VBox(leftDock);
        VBox.setVgrow(leftDock, Priority.ALWAYS);
        leftWrapper.setPadding(new Insets(16, 0, 16, 16));
        setLeft(leftWrapper);

        StackPane paperFrame = new StackPane(drawingCanvas);
        paperFrame.setMaxSize(800, 540);
        paperFrame.getStyleClass().add("canvas-paper");

        StackPane centerWorkspace = new StackPane(paperFrame);
        centerWorkspace.setPadding(new Insets(16));
        setCenter(centerWorkspace);

        VBox rightDock = new VBox(14);
        rightDock.setPrefWidth(195);
        rightDock.getStyleClass().add("studio-dock");

        Label brushHeader = new Label("DIMENSIONE TRATTO");
        brushHeader.getStyleClass().add("panel-section-title");

        StackPane previewBox = new StackPane();
        previewBox.setPrefHeight(54);
        previewBox.setStyle("-fx-background-color: #0F172A; -fx-background-radius: 12px;");
        brushPreviewCircle = new Circle(6, selectedColor);
        previewBox.getChildren().add(brushPreviewCircle);

        Label sizeLabel = new Label("Spessore: 6 px");
        sizeLabel.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 12px; -fx-font-weight: bold;");

        Slider sizeSlider = new Slider(2, 42, 6);
        sizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double size = Math.round(newVal.doubleValue());
            drawingCanvas.setBrushSize(size);
            sizeLabel.setText("Spessore: " + (int) size + " px");
            brushPreviewCircle.setRadius(Math.min(size / 1.6, 22));
        });

        Label colorHeader = new Label("TAVOLOZZA COLORI");
        colorHeader.getStyleClass().add("panel-section-title");
        VBox.setMargin(colorHeader, new Insets(8, 0, 0, 0));

        GridPane paletteGrid = new GridPane();
        paletteGrid.setHgap(8);
        paletteGrid.setVgap(8);
        paletteGrid.setAlignment(Pos.CENTER);

        String[] hexColors = {
                "#0F172A", "#64748B", "#EF4444", "#F97316",
                "#F59E0B", "#10B981", "#06B6D4", "#3B82F6",
                "#6366F1", "#A855F7", "#EC4899", "#78350F"
        };

        ColorPicker colorPicker = new ColorPicker(selectedColor);
        colorPicker.setMaxWidth(Double.MAX_VALUE);
        colorPicker.setOnAction(e -> {
            selectedColor = colorPicker.getValue();
            activateBrush();
        });

        for (int i = 0; i < hexColors.length; i++) {
            String hex = hexColors[i];
            Button swatch = new Button();
            swatch.getStyleClass().add("color-swatch");
            swatch.setStyle("-fx-background-color: " + hex + ";");
            swatch.setOnAction(e -> {
                selectedColor = Color.web(hex);
                colorPicker.setValue(selectedColor);
                activateBrush();
            });
            paletteGrid.add(swatch, i % 4, i / 4);
        }

        rightDock.getChildren().addAll(
                brushHeader, previewBox, sizeLabel, sizeSlider,
                colorHeader, paletteGrid, colorPicker
        );
        VBox rightWrapper = new VBox(rightDock);
        rightWrapper.setPadding(new Insets(16, 16, 16, 0));
        setRight(rightWrapper);

        boolean catEnabled = prefs.getBoolean(SettingsView.KEY_CAT_LAYOUT, true);
        Label statusLabel = new Label(catEnabled ? "🐾 Cat Paint Pro Studio • Tela 800×540 px 🐱" : "Cat Paint Pro Studio • Tela 800×540 px");
        statusLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        HBox statusBar = new HBox(statusLabel);
        statusBar.setAlignment(Pos.CENTER);
        statusBar.setPadding(new Insets(4, 0, 8, 0));
        setBottom(statusBar);

        activateBrush();
    }

    private void activateBrush() {
        drawingCanvas.setColor(selectedColor);
        brushPreviewCircle.setFill(selectedColor);
        btnBrush.getStyleClass().removeAll("tool-btn", "tool-btn-active");
        btnBrush.getStyleClass().add("tool-btn-active");
        btnEraser.getStyleClass().removeAll("tool-btn", "tool-btn-active");
        btnEraser.getStyleClass().add("tool-btn");
    }

    private void activateEraser() {
        drawingCanvas.setEraser(true);
        brushPreviewCircle.setFill(Color.WHITE);
        btnEraser.getStyleClass().removeAll("tool-btn", "tool-btn-active");
        btnEraser.getStyleClass().add("tool-btn-active");
        btnBrush.getStyleClass().removeAll("tool-btn", "tool-btn-active");
        btnBrush.getStyleClass().add("tool-btn");
    }

    private Button createHeaderButton(String text, EventHandler<ActionEvent> action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("tool-btn");
        btn.setMinWidth(Region.USE_PREF_SIZE);
        btn.setOnAction(action);
        return btn;
    }

    private Button createDockButton(String text, EventHandler<ActionEvent> action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("tool-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(action);
        return btn;
    }

    private void confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Uscita");
        alert.setHeaderText("Vuoi uscire da Cat Paint Studio?");
        alert.setContentText("Eventuali modifiche non salvate andranno perse.");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Platform.exit();
                System.exit(0);
            }
        });
    }

    private void showTextDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Aggiungi Testo");
        dialog.setHeaderText("Inserisci il testo da applicare al disegno:");
        dialog.showAndWait().ifPresent(drawingCanvas::drawText);
    }
}
