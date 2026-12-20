package com.catpaint.catpaint;

import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ImageSaver {

    public static void save(Stage stage, DrawingCanvas canvas, String format) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva Disegno");
        fileChooser.setInitialFileName("CatPaint_" + System.currentTimeMillis() + "." + format);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(format.toUpperCase(), "*." + format));
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                canvas.saveToFile(file, format);
                showInfo("Salvataggio completato", "Disegno salvato in " + format.toUpperCase() + "! 🐾");
            } catch (Exception ex) {
                showError("Errore: " + ex.getMessage());
            }
        }
    }

    public static void saveText(Stage stage, String content) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva Note");
        fileChooser.setInitialFileName("CatNotes_" + System.currentTimeMillis() + ".txt");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File di testo (*.txt)", "*.txt"));
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
                showInfo("Note salvate", "Testo salvato correttamente in .txt! 📝🐾");
            } catch (Exception ex) {
                showError("Errore salvataggio testo: " + ex.getMessage());
            }
        }
    }

    private static void showInfo(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg);
        alert.setHeaderText(header);
        alert.showAndWait();
    }

    private static void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }
}
