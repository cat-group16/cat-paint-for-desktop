package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.prefs.Preferences;

public class PaintView extends BorderPane {

    private final MainApp app;
    private final DrawingCanvas drawingCanvas;
    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
    private final Button btnEraser;

    public PaintView(MainApp app) {
        this.app = app;
        getStyleClass().add("canvas-workspace");

        drawingCanvas = new DrawingCanvas(940, 540);

        HBox toolbar = new HBox(6);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar-modern");

        Button btnMenu = createToolButton("← Menu", e -> app.showMenuView());

        Button cBlack = createColorButton("#1E293B", Color.web("#1E293B"));
        Button cRed = createColorButton("#EF4444", Color.web("#EF4444"));
        Button cBlue = createColorButton("#3B82F6", Color.web("#3B82F6"));
        Button cGreen = createColorButton("#10B981", Color.web("#10B981"));
        Button cYellow = createColorButton("#F59E0B", Color.web("#F59E0B"));
        Button cPink = createColorButton("#EC4899", Color.web("#EC4899"));

        ColorPicker colorPicker = new ColorPicker(Color.BLACK);
        colorPicker.setPrefWidth(40);
        colorPicker.setMinWidth(Region.USE_PREF_SIZE);
        colorPicker.setTooltip(new Tooltip("Scegli qualsiasi colore"));
        colorPicker.setOnAction(e -> {
            setActiveEraserStyle(false);
            drawingCanvas.setColor(colorPicker.getValue());
        });

        Label sizeLabel = new Label("6px");
        sizeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-min-width: 34px;");
        Slider sizeSlider = new Slider(2, 40, 6);
        sizeSlider.setPrefWidth(80);
        sizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double size = Math.round(newVal.doubleValue());
            drawingCanvas.setBrushSize(size);
            sizeLabel.setText((int) size + "px");
        });

        btnEraser = createToolButton("Gomma", e -> {
            drawingCanvas.setEraser(true);
            setActiveEraserStyle(true);
        });

        Button btnUndo = createToolButton("↩ Annulla", e -> drawingCanvas.undo());
        Button btnAddText = createToolButton("T Testo", e -> showTextDialog());
        Button btnAddImage = createToolButton("🖼 Immagine", e -> loadImage());
        Button btnClear = createToolButton("Pulisci", e -> drawingCanvas.clearCanvas());

        MenuButton btnSave = new MenuButton("💾 Salva");
        btnSave.getStyleClass().add("tool-btn");
        btnSave.setMinWidth(Region.USE_PREF_SIZE);
        MenuItem savePng = new MenuItem("Salva come PNG (Alta qualità)");
        savePng.setOnAction(e -> saveDrawing("png"));
        MenuItem saveJpg = new MenuItem("Salva come JPG");
        saveJpg.setOnAction(e -> saveDrawing("jpg"));
        btnSave.getItems().addAll(savePng, saveJpg);

        Button btnSettings = createToolButton("⚙", e -> app.showSettingsView());

        Button btnExit = new Button("✕ Esci");
        btnExit.getStyleClass().add("btn-exit-small");
        btnExit.setMinWidth(Region.USE_PREF_SIZE);
        btnExit.setTooltip(new Tooltip("Esci da Cat Paint"));
        btnExit.setOnAction(e -> confirmExit());

        toolbar.getChildren().addAll(
                btnMenu, new Separator(),
                cBlack, cRed, cBlue, cGreen, cYellow, cPink, colorPicker,
                new Separator(), sizeSlider, sizeLabel,
                new Separator(), btnEraser, btnUndo, btnAddText, btnAddImage, btnClear, btnSave, btnSettings, btnExit
        );

        VBox topWrapper = new VBox(8, toolbar);
        topWrapper.setPadding(new Insets(12, 16, 6, 16));
        setTop(topWrapper);

        StackPane paperFrame = new StackPane(drawingCanvas);
        paperFrame.setMaxSize(940, 540);
        paperFrame.getStyleClass().add("canvas-paper");

        StackPane centerWorkspace = new StackPane(paperFrame);
        centerWorkspace.setPadding(new Insets(10, 20, 10, 20));
        setCenter(centerWorkspace);

        boolean catEnabled = prefs.getBoolean(SettingsView.KEY_CAT_LAYOUT, true);
        Label statusLabel = new Label(catEnabled ? "🐾 Cat Paint Studio • Pronto a disegnare 🐱" : "Cat Paint Studio • Area di lavoro 940x540");
        statusLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        HBox statusBar = new HBox(statusLabel);
        statusBar.setAlignment(Pos.CENTER);
        statusBar.setPadding(new Insets(6));
        setBottom(statusBar);
    }

    private void confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Uscita");
        alert.setHeaderText("Vuoi davvero uscire da Cat Paint?");
        alert.setContentText("Eventuali modifiche non salvate andranno perse.");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Platform.exit();
                System.exit(0);
            }
        });
    }

    private Button createToolButton(String text, EventHandler<ActionEvent> action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("tool-btn");
        btn.setMinWidth(Region.USE_PREF_SIZE);
        btn.setOnAction(action);
        return btn;
    }

    private Button createColorButton(String hex, Color color) {
        Button btn = new Button();
        btn.getStyleClass().add("color-swatch");
        btn.setStyle("-fx-background-color: " + hex + ";");
        btn.setOnAction(e -> {
            setActiveEraserStyle(false);
            drawingCanvas.setColor(color);
        });
        return btn;
    }

    private void setActiveEraserStyle(boolean active) {
        btnEraser.getStyleClass().removeAll("tool-btn", "tool-btn-active");
        btnEraser.getStyleClass().add(active ? "tool-btn-active" : "tool-btn");
    }

    private void showTextDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Aggiungi Testo");
        dialog.setHeaderText("Scrivi il testo da inserire sul foglio:");
        dialog.showAndWait().ifPresent(drawingCanvas::drawText);
    }

    private void loadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleziona un'immagine");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Immagini", "*.png", "*.jpg", "*.jpeg", "*.bmp"));
        File file = fileChooser.showOpenDialog(app.getPrimaryStage());
        if (file != null) {
            drawingCanvas.drawImage(new Image(file.toURI().toString()));
        }
    }

    private void saveDrawing(String format) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva Disegno");
        fileChooser.setInitialFileName("CatPaint_" + System.currentTimeMillis() + "." + format);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(format.toUpperCase(), "*." + format));
        File file = fileChooser.showSaveDialog(app.getPrimaryStage());
        if (file != null) {
            try {
                drawingCanvas.saveToFile(file, format);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Disegno salvato in " + format.toUpperCase() + "! 🐾");
                alert.setHeaderText("Salvataggio completato");
                alert.showAndWait();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Errore: " + ex.getMessage()).showAndWait();
            }
        }
    }
}
