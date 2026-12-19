package com.catpaint.catpaint;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Stack;

public class DrawingCanvas extends Canvas {

    private final GraphicsContext gc;
    private Color currentColor = Color.BLACK;
    private boolean isEraser = false;
    private double brushSize = 6.0;
    private final Stack<WritableImage> undoStack = new Stack<>();

    public DrawingCanvas(double width, double height) {
        super(width, height);
        this.gc = getGraphicsContext2D();
        setupCanvas();
    }

    private void setupCanvas() {
        clearCanvas();
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);

        setOnMousePressed(e -> {
            saveStateForUndo();
            gc.beginPath();
            gc.moveTo(e.getX(), e.getY());
            gc.setStroke(isEraser ? Color.WHITE : currentColor);
            gc.setLineWidth(isEraser ? brushSize * 2.2 : brushSize);
            gc.stroke();
        });

        setOnMouseDragged(e -> {
            gc.lineTo(e.getX(), e.getY());
            gc.stroke();
        });
    }

    private void saveStateForUndo() {
        if (undoStack.size() >= 15) {
            undoStack.remove(0);
        }
        WritableImage snap = new WritableImage((int) getWidth(), (int) getHeight());
        snapshot(new SnapshotParameters(), snap);
        undoStack.push(snap);
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            WritableImage previous = undoStack.pop();
            gc.drawImage(previous, 0, 0);
        }
    }

    public void setColor(Color color) {
        this.isEraser = false;
        this.currentColor = color;
    }

    public void setEraser(boolean eraser) {
        this.isEraser = eraser;
    }

    public void setBrushSize(double size) {
        this.brushSize = size;
    }

    public void clearCanvas() {
        saveStateForUndo();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, getWidth(), getHeight());
    }

    public void drawText(String text) {
        if (text == null || text.isEmpty()) return;
        saveStateForUndo();
        gc.setFill(currentColor);
        gc.setFont(new Font("Segoe UI", 32));
        gc.fillText(text, getWidth() / 2 - (text.length() * 8), getHeight() / 2);
    }

    public void drawImage(Image img) {
        if (img == null) return;
        saveStateForUndo();
        double scale = Math.min(getWidth() / img.getWidth(), getHeight() / img.getHeight());
        double w = img.getWidth() * scale;
        double h = img.getHeight() * scale;
        gc.drawImage(img, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h);
    }

    public void saveToFile(File file, String format) throws Exception {
        int width = (int) getWidth();
        int height = (int) getHeight();

        WritableImage writableImage = new WritableImage(width, height);
        snapshot(new SnapshotParameters(), writableImage);
        PixelReader pixelReader = writableImage.getPixelReader();

        int imageType = format.equalsIgnoreCase("jpg") ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
        BufferedImage bufferedImage = new BufferedImage(width, height, imageType);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                bufferedImage.setRGB(x, y, pixelReader.getArgb(x, y));
            }
        }
        ImageIO.write(bufferedImage, format.toLowerCase(), file);
    }
}
