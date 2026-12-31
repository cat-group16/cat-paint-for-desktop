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
        setStyle("-fx-background-color: #0B1120;");

        drawingCanvas = new DrawingCanvas(800, 540);
        boolean xmasEnabled = prefs.getBoolean(SettingsView.KEY_XMAS_MODE, true);

        BorderPane header = new BorderPane();
        header.getStyleClass().add("studio-header");
        header.setStyle(
                "-fx-background-color: #1E293B;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.08);" +
                        "-fx-border-width: 0 0 1 0;"
        );

        Label studioTitle = new Label(xmasEnabled ? "🎄 Cat Paint Xmas Studio" : "🎨 Cat Paint Studio");
        studioTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        HBox leftHeader = new HBox(12, createHeaderButton(LanguageManager.t("back_menu"), e -> app.showMenuView()), studioTitle);
        leftHeader.setAlignment(Pos.CENTER_LEFT);

        MenuButton btnSave = new MenuButton(LanguageManager.t("save"));
        btnSave.getStyleClass().add("export-menu-btn");
        btnSave.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.12); -fx-border-radius: 12px; -fx-background-radius: 12px;");
        btnSave.setMinWidth(Region.USE_PREF_SIZE);

        MenuItem savePng = new MenuItem("PNG");
        savePng.setOnAction(e -> FileManager.saveDrawing(app.getPrimaryStage(), drawingCanvas, "png"));
        MenuItem saveJpg = new MenuItem("JPG");
        saveJpg.setOnAction(e -> FileManager.saveDrawing(app.getPrimaryStage(), drawingCanvas, "jpg"));
        MenuItem savePdf = new MenuItem("PDF");
        savePdf.setOnAction(e -> FileManager.exportAsPdf(app.getPrimaryStage(), drawingCanvas));
        btnSave.getItems().addAll(savePng, saveJpg, savePdf);

        HBox rightHeader = new HBox(10,
                createHeaderButton(LanguageManager.t("undo"), e -> drawingCanvas.undo()),
                createHeaderButton(LanguageManager.t("clear"), e -> drawingCanvas.clearCanvas()),
                createHeaderButton(LanguageManager.t("open"), e -> FileManager.openSavedDrawing(app.getPrimaryStage(), drawingCanvas)),
                btnSave,
                createHeaderButton("⚙", e -> app.showSettingsView())
        );
        rightHeader.setAlignment(Pos.CENTER_RIGHT);
        header.setLeft(leftHeader);
        header.setRight(rightHeader);

        if (xmasEnabled) {
            setTop(new VBox(header, ChristmasDecorations.createChristmasLightsBar()));
        } else {
            setTop(header);
        }

        VBox leftDock = new VBox(10);
        leftDock.setPrefWidth(160);
        leftDock.getStyleClass().add("studio-dock");
        leftDock.setStyle("-fx-background-color: #1E293B; -fx-background-radius: 18px; -fx-padding: 14px; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 18px;");

        Label toolsHeader = new Label(LanguageManager.t("tools"));
        toolsHeader.getStyleClass().add("panel-section-title");
        toolsHeader.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94A3B8;");

        btnBrush = createDockButton(LanguageManager.t("brush"), e -> activateBrush());
        btnEraser = createDockButton(LanguageManager.t("eraser"), e -> activateEraser());

        Label importHeader = new Label(LanguageManager.t("insert"));
        importHeader.getStyleClass().add("panel-section-title");
        importHeader.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94A3B8;");
        VBox.setMargin(importHeader, new Insets(10, 0, 0, 0));

        Button btnImage = createDockButton(LanguageManager.t("image"), e -> FileManager.loadImage(app.getPrimaryStage(), drawingCanvas));
        Button btnPdf = createDockButton(LanguageManager.t("pdf"), e -> FileManager.loadPdf(app.getPrimaryStage(), drawingCanvas));

        leftDock.getChildren().addAll(toolsHeader, btnBrush, btnEraser, importHeader, btnImage, btnPdf);

        if (xmasEnabled) {
            Label xmasHeader = new Label("TIMBRI NATALE");
            xmasHeader.getStyleClass().add("panel-section-title");
            xmasHeader.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94A3B8;");
            VBox.setMargin(xmasHeader, new Insets(10, 0, 0, 0));
            HBox stamps = new HBox(6,
                    createHeaderButton("🎄", e -> drawingCanvas.drawText("🎄")),
                    createHeaderButton("🎁", e -> drawingCanvas.drawText("🎁")),
                    createHeaderButton("🎅", e -> drawingCanvas.drawText("🎅"))
            );
            leftDock.getChildren().addAll(xmasHeader, stamps);
        }

        Region dockSpacer = new Region();
        VBox.setVgrow(dockSpacer, Priority.ALWAYS);

        Button btnExit = new Button(LanguageManager.t("menu_exit"));
        btnExit.getStyleClass().add("btn-exit-small");
        btnExit.setStyle("-fx-background-color: rgba(239, 68, 68, 0.22); -fx-text-fill: #FCA5A5; -fx-border-color: rgba(239, 68, 68, 0.45); -fx-border-radius: 10px; -fx-background-radius: 10px;");
        btnExit.setMaxWidth(Double.MAX_VALUE);
        btnExit.setOnAction(e -> confirmExit());

        leftDock.getChildren().addAll(dockSpacer, btnExit);
        VBox leftWrapper = new VBox(leftDock);
        leftWrapper.setStyle("-fx-background-color: #0B1120;");
        VBox.setVgrow(leftDock, Priority.ALWAYS);
        leftWrapper.setPadding(new Insets(16, 0, 16, 16));
        setLeft(leftWrapper);

        StackPane paperFrame = new StackPane(drawingCanvas);
        paperFrame.setMaxSize(800, 540);
        paperFrame.getStyleClass().add("canvas-paper");
        StackPane centerWorkspace = new StackPane(paperFrame);
        centerWorkspace.setStyle("-fx-background-color: #0B1120;");
        centerWorkspace.setPadding(new Insets(16));
        setCenter(centerWorkspace);

        VBox rightDock = new VBox(14);
        rightDock.setPrefWidth(195);
        rightDock.getStyleClass().add("studio-dock");
        rightDock.setStyle("-fx-background-color: #1E293B; -fx-background-radius: 18px; -fx-padding: 14px; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 18px;");

        Label brushHeader = new Label(LanguageManager.t("stroke_size"));
        brushHeader.getStyleClass().add("panel-section-title");
        brushHeader.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94A3B8;");

        StackPane previewBox = new StackPane();
        previewBox.setPrefHeight(54);
        previewBox.setStyle("-fx-background-color: #0F172A; -fx-background-radius: 12px;");
        brushPreviewCircle = new Circle(6, selectedColor);
        previewBox.getChildren().add(brushPreviewCircle);

        Label sizeLabel = new Label(LanguageManager.t("thickness") + ": 6 px");
        sizeLabel.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px; -fx-font-weight: bold;");

        Slider sizeSlider = new Slider(2, 42, 6);
        sizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double size = Math.round(newVal.doubleValue());
            drawingCanvas.setBrushSize(size);
            sizeLabel.setText(LanguageManager.t("thickness") + ": " + (int) size + " px");
            brushPreviewCircle.setRadius(Math.min(size / 1.6, 22));
        });

        Label colorHeader = new Label(LanguageManager.t("palette"));
        colorHeader.getStyleClass().add("panel-section-title");
        colorHeader.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94A3B8;");

        GridPane paletteGrid = new GridPane();
        paletteGrid.setHgap(8);
        paletteGrid.setVgap(8);
        paletteGrid.setAlignment(Pos.CENTER);

        String[] hexColors = {"#0F172A", "#64748B", "#EF4444", "#F97316", "#F59E0B", "#10B981", "#06B6D4", "#3B82F6", "#6366F1", "#A855F7", "#EC4899", "#78350F"};
        ColorPicker colorPicker = new ColorPicker(selectedColor);
        colorPicker.setMaxWidth(Double.MAX_VALUE);
        colorPicker.setOnAction(e -> { selectedColor = colorPicker.getValue(); activateBrush(); });

        for (int i = 0; i < hexColors.length; i++) {
            String hex = hexColors[i];
            Button swatch = new Button();
            swatch.getStyleClass().add("color-swatch");
            swatch.setStyle("-fx-background-color: " + hex + ";");
            swatch.setOnAction(e -> { selectedColor = Color.web(hex); colorPicker.setValue(selectedColor); activateBrush(); });
            paletteGrid.add(swatch, i % 4, i / 4);
        }

        rightDock.getChildren().addAll(brushHeader, previewBox, sizeLabel, sizeSlider, colorHeader, paletteGrid, colorPicker);
        VBox rightWrapper = new VBox(rightDock);
        rightWrapper.setStyle("-fx-background-color: #0B1120;");
        rightWrapper.setPadding(new Insets(16, 16, 16, 0));
        setRight(rightWrapper);

        boolean catEnabled = prefs.getBoolean(SettingsView.KEY_CAT_LAYOUT, true);
        Label statusLabel = new Label(catEnabled ? "🐾 Cat Paint Pro Studio • 800×540 px 🐱" : "Cat Paint Pro Studio • 800×540 px");
        statusLabel.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        HBox statusBar = new HBox(statusLabel);
        statusBar.setStyle("-fx-background-color: #0B1120;");
        statusBar.setAlignment(Pos.CENTER);
        statusBar.setPadding(new Insets(4, 0, 8, 0));
        setBottom(statusBar);

        activateBrush();
    }

    private void activateBrush() {
        drawingCanvas.setColor(selectedColor);
        brushPreviewCircle.setFill(selectedColor);
        btnBrush.getStyleClass().setAll("tool-btn-active");
        btnBrush.setStyle("-fx-background-color: rgba(244, 63, 94, 0.25); -fx-text-fill: #FDA4AF; -fx-border-color: #F43F5E; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-weight: bold;");
        btnEraser.getStyleClass().setAll("tool-btn");
        btnEraser.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 12px; -fx-background-radius: 12px;");
    }

    private void activateEraser() {
        drawingCanvas.setEraser(true);
        brushPreviewCircle.setFill(Color.WHITE);
        btnEraser.getStyleClass().setAll("tool-btn-active");
        btnEraser.setStyle("-fx-background-color: rgba(244, 63, 94, 0.25); -fx-text-fill: #FDA4AF; -fx-border-color: #F43F5E; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-weight: bold;");
        btnBrush.getStyleClass().setAll("tool-btn");
        btnBrush.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 12px; -fx-background-radius: 12px;");
    }

    private Button createHeaderButton(String text, EventHandler<ActionEvent> action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("tool-btn");
        btn.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 12px; -fx-background-radius: 12px;");
        btn.setMinWidth(Region.USE_PREF_SIZE);
        btn.setOnAction(action);
        return btn;
    }

    private Button createDockButton(String text, EventHandler<ActionEvent> action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("tool-btn");
        btn.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 12px; -fx-background-radius: 12px;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(action);
        return btn;
    }

    private void confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cat Paint Studio");
        alert.setHeaderText(LanguageManager.t("menu_exit"));
        alert.showAndWait().ifPresent(r -> { if (r == ButtonType.OK) { Platform.exit(); System.exit(0); } });
    }
}