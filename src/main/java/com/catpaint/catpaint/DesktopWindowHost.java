package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.prefs.Preferences;

public class DesktopWindowHost extends StackPane {

    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
    private final StackPane desktopArea = new StackPane();
    private final HBox taskbar = new HBox(8);

    public DesktopWindowHost() {
        getStyleClass().add("menu-container");
        setStyle("-fx-background-color: linear-gradient(to bottom right, #0F172A, #1E1B4B);");

        boolean xmasEnabled = prefs.getBoolean(SettingsView.KEY_XMAS_MODE, true);

        desktopArea.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        desktopArea.setStyle("-fx-background-color: transparent;");

        taskbar.setAlignment(Pos.CENTER_LEFT);
        taskbar.setPadding(new Insets(6, 12, 6, 12));
        taskbar.setStyle(
                "-fx-background-color: #0F172A;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.10);" +
                        "-fx-border-width: 1 0 0 0;"
        );

        VBox layout = new VBox(desktopArea, taskbar);
        layout.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(desktopArea, Priority.ALWAYS);

        if (xmasEnabled) {
            getChildren().addAll(ChristmasDecorations.createSnowOverlay(1240, 760), layout);
        } else {
            getChildren().add(layout);
        }
    }

    public WindowFrame openWindow(String title, Node content, double width, double height, Runnable onClose) {
        Button taskBtn = new Button(title);
        taskBtn.getStyleClass().add("tool-btn");
        taskBtn.setStyle("-fx-text-fill: #F8FAFC; -fx-background-color: #1E293B;");

        final WindowFrame[] holder = new WindowFrame[1];

        WindowFrame frame = new WindowFrame(
                title,
                content,
                width,
                height,
                () -> {
                    WindowFrame target = holder[0];
                    if (target != null) {
                        desktopArea.getChildren().removeIf(n -> n == target);
                    }
                    taskbar.getChildren().remove(taskBtn);
                    if (onClose != null) {
                        onClose.run();
                    }
                },
                minimized -> taskBtn.setStyle(minimized
                        ? "-fx-background-color: rgba(56, 189, 248, 0.25); -fx-text-fill: #7DD3FC;"
                        : "-fx-text-fill: #F8FAFC; -fx-background-color: #1E293B;")
        );

        holder[0] = frame;

        taskBtn.setOnAction(e -> {
            if (!desktopArea.getChildren().contains(frame)) {
                desktopArea.getChildren().add(frame);
            }
            if (frame.isMinimized()) {
                frame.toggleMinimize();
            }
            frame.toFront();
        });

        desktopArea.getChildren().add(frame);
        taskbar.getChildren().add(taskBtn);
        frame.toFront();
        return frame;
    }
}