package com.catpaint.catpaint;

import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class FileManager {

    public static void openSavedDrawing(Stage stage, DrawingCanvas canvas) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Apri Disegno Salvato");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Tutti i disegni (*.png, *.jpg, *.pdf)", "*.png", "*.jpg", "*.jpeg", "*.pdf"),
                new FileChooser.ExtensionFilter("Immagini (*.png, *.jpg)", "*.png", "*.jpg", "*.jpeg"),
                new FileChooser.ExtensionFilter("Documenti PDF (*.pdf)", "*.pdf")
        );
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            if (file.getName().toLowerCase().endsWith(".pdf")) {
                canvas.clearCanvas();
                renderPdfToCanvas(file, canvas);
            } else {
                canvas.clearCanvas();
                canvas.drawImage(new Image(file.toURI().toString()));
            }
        }
    }

    public static void loadImage(Stage stage, DrawingCanvas canvas) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importa Immagine");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Immagini", "*.png", "*.jpg", "*.jpeg", "*.bmp"));
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            canvas.drawImage(new Image(file.toURI().toString()));
        }
    }

    public static void loadPdf(Stage stage, DrawingCanvas canvas) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importa PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File PDF", "*.pdf"));
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            renderPdfToCanvas(file, canvas);
        }
    }

    private static void renderPdfToCanvas(File file, DrawingCanvas canvas) {
        try (PDDocument document = Loader.loadPDF(file)) {
            if (document.getNumberOfPages() > 0) {
                PDFRenderer renderer = new PDFRenderer(document);
                BufferedImage bim = renderer.renderImageWithDPI(0, 150);
                int w = bim.getWidth();
                int h = bim.getHeight();
                WritableImage fxImage = new WritableImage(w, h);
                PixelWriter pw = fxImage.getPixelWriter();
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        pw.setArgb(x, y, bim.getRGB(x, y));
                    }
                }
                canvas.drawImage(fxImage);
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Errore caricamento PDF:\n" + ex.getMessage()).showAndWait();
        }
    }

    public static void saveDrawing(Stage stage, DrawingCanvas canvas, String format) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva Disegno");
        fileChooser.setInitialFileName("CatPaint_" + System.currentTimeMillis() + "." + format);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(format.toUpperCase(), "*." + format));
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                canvas.saveToFile(file, format);
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Disegno salvato in " + format.toUpperCase() + "! 🐾");
                alert.setHeaderText("Salvataggio completato");
                alert.showAndWait();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Errore: " + ex.getMessage()).showAndWait();
            }
        }
    }

    public static void exportAsPdf(Stage stage, DrawingCanvas canvas) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Esporta come PDF");
        fileChooser.setInitialFileName("CatPaint_" + System.currentTimeMillis() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                File tempPng = File.createTempFile("catpaint_export_", ".png");
                canvas.saveToFile(tempPng, "png");
                BufferedImage bufferedImage = ImageIO.read(tempPng);

                try (PDDocument doc = new PDDocument()) {
                    PDPage page = new PDPage(new PDRectangle(bufferedImage.getWidth(), bufferedImage.getHeight()));
                    doc.addPage(page);
                    PDImageXObject pdImage = LosslessFactory.createFromImage(doc, bufferedImage);
                    try (PDPageContentStream contentStream = new PDPageContentStream(doc, page)) {
                        contentStream.drawImage(pdImage, 0, 0);
                    }
                    doc.save(file);
                }
                tempPng.delete();

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Disegno esportato come PDF! 📄🐾");
                alert.setHeaderText("Esportazione PDF completata");
                alert.showAndWait();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Errore esportazione PDF:\n" + ex.getMessage()).showAndWait();
            }
        }
    }
}
