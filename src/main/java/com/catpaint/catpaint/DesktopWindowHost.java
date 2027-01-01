package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.prefs.Preferences;

public class DesktopWindowHost extends StackPane {

    private final Pane desktopLayer = new Pane();
    private final HBox taskBar = new HBox(8);
    private final Map<String, WindowEntry> windows = new LinkedHashMap<>();
    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);

    private static class WindowEntry {
        final String title;
        final VBox frame;
        final Button taskButton;
        boolean minimized = false;
        boolean maximized = false;
        boolean customPositioned = false;
        double prevX, prevY, prevW, prevH;

        WindowEntry(String title, VBox frame, Button taskButton) {
            this.title = title;
            this.frame = frame;
            this.taskButton = taskButton;
        }
    }

    public DesktopWindowHost() {
        setStyle("-fx-background-color: linear-gradient(to bottom right, #0F172A, #1E1B4B);");

        desktopLayer.setPickOnBounds(false);

        taskBar.setAlignment(Pos.CENTER_LEFT);
        taskBar.setPadding(new Insets(6, 12, 6, 12));
        taskBar.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.92);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.10);" +
                        "-fx-border-width: 1 0 0 0;"
        );

        VBox layout = new VBox();
        VBox.setVgrow(desktopLayer, Priority.ALWAYS);
        layout.getChildren().addAll(desktopLayer, taskBar);

        getChildren().add(layout);

        if (prefs.getBoolean(SettingsView.KEY_XMAS_MODE, true)) {
            Node snowOverlay = ChristmasDecorations.createSnowOverlay(1240, 760);
            snowOverlay.setMouseTransparent(true);
            getChildren().add(snowOverlay);
        }

        widthProperty().addListener((obs, oldVal, newVal) -> centerUnmovedWindows());
        heightProperty().addListener((obs, oldVal, newVal) -> centerUnmovedWindows());
    }

    public void attachStartMenu(MainApp app) {
        Button btnStart = new Button("🐱 Start");
        btnStart.setStyle(
                "-fx-background-color: linear-gradient(to right, #F43F5E, #EC4899);" +
                        "-fx-text-fill: #FFFFFF;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 6px 14px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-cursor: hand;"
        );

        ContextMenu startMenu = new ContextMenu();
        startMenu.setStyle(
                "-fx-background-color: #1E293B;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                        "-fx-border-radius: 12px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-padding: 6px;"
        );

        MenuItem itemDraw = createStartItem(LanguageManager.t("menu_draw"), app::showPaintView);
        MenuItem itemNotes = createStartItem(LanguageManager.t("menu_write"), app::showNotesView);
        MenuItem itemSettings = createStartItem(LanguageManager.t("menu_settings"), app::showSettingsView);
        MenuItem itemLogin = createStartItem(LanguageManager.t("menu_login"), app::showLoginView);
        MenuItem itemHelp = createStartItem(LanguageManager.t("help_title"), () -> openWindow(
                LanguageManager.t("help_title"),
                new HelpView(app),
                700,
                540,
                null
        ));
        MenuItem itemTutorial = createStartItem("🐱 " + LanguageManager.t("help_open_tutorial"), () -> openWindow(
                LanguageManager.t("help_open_tutorial"),
                new TutorialView(app),
                620,
                560,
                null
        ));
        MenuItem itemExit = createStartItem(LanguageManager.t("menu_exit"), () -> app.getPrimaryStage().close());

        startMenu.getItems().addAll(
                itemDraw,
                itemNotes,
                new SeparatorMenuItem(),
                itemSettings,
                itemLogin,
                itemHelp,
                itemTutorial,
                new SeparatorMenuItem(),
                itemExit
        );

        btnStart.setOnAction(e -> {
            if (startMenu.isShowing()) {
                startMenu.hide();
            } else {
                startMenu.show(btnStart, Side.TOP, 0, -6);
            }
        });

        if (!taskBar.getChildren().contains(btnStart)) {
            taskBar.getChildren().add(0, btnStart);
        }
    }

    private MenuItem createStartItem(String text, Runnable action) {
        MenuItem item = new MenuItem(text);
        item.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 13px; -fx-padding: 6px 14px;");
        item.setOnAction(e -> action.run());
        return item;
    }

    public void openWindow(String title, Node content, double width, double height, Runnable onClose) {
        if (windows.containsKey(title)) {
            WindowEntry existing = windows.get(title);
            restoreOrFocus(existing);
            return;
        }

        VBox frame = new VBox();
        frame.setPrefSize(width, height);
        frame.setMinSize(320, 220);
        frame.setStyle(
                "-fx-background-color: #1E293B;" +
                        "-fx-background-radius: 14px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 14px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.55), 24, 0, 0, 8);"
        );

        HBox titleBar = new HBox(8);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(8, 12, 8, 14));
        titleBar.setStyle(
                "-fx-background-color: #0F172A;" +
                        "-fx-background-radius: 14px 14px 0 0;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.08);" +
                        "-fx-border-width: 0 0 1 0;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 13px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnMin = createCaptionButton("—");
        Button btnMax = createCaptionButton("□");
        Button btnClose = createCaptionButton("✕");

        titleBar.getChildren().addAll(titleLabel, spacer, btnMin, btnMax, btnClose);

        VBox body = new VBox(content);
        VBox.setVgrow(content, Priority.ALWAYS);
        VBox.setVgrow(body, Priority.ALWAYS);

        frame.getChildren().addAll(titleBar, body);

        Button taskBtn = new Button(title);
        taskBtn.setStyle(
                "-fx-background-color: #1E293B;" +
                        "-fx-text-fill: #F8FAFC;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 6px 12px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.12);" +
                        "-fx-border-radius: 8px;" +
                        "-fx-cursor: hand;"
        );

        WindowEntry entry = new WindowEntry(title, frame, taskBtn);
        windows.put(title, entry);

        positionCentered(entry, windows.size() - 1);
        Platform.runLater(() -> positionCentered(entry, getIndexOf(entry)));

        final double[] dragOffset = new double[2];
        titleBar.setOnMousePressed(e -> {
            frame.toFront();
            dragOffset[0] = e.getSceneX() - frame.getLayoutX();
            dragOffset[1] = e.getSceneY() - frame.getLayoutY();
        });
        titleBar.setOnMouseDragged(e -> {
            if (!entry.maximized) {
                entry.customPositioned = true;
                frame.setLayoutX(Math.max(0, e.getSceneX() - dragOffset[0]));
                frame.setLayoutY(Math.max(0, e.getSceneY() - dragOffset[1]));
            }
        });

        btnMin.setOnAction(e -> {
            entry.minimized = true;
            frame.setVisible(false);
            frame.setManaged(false);
        });

        btnMax.setOnAction(e -> {
            if (!entry.maximized) {
                entry.prevX = frame.getLayoutX();
                entry.prevY = frame.getLayoutY();
                entry.prevW = frame.getPrefWidth();
                entry.prevH = frame.getPrefHeight();

                frame.setLayoutX(0);
                frame.setLayoutY(0);
                double w = desktopLayer.getWidth() > 0 ? desktopLayer.getWidth() : getEffectiveWidth();
                double h = desktopLayer.getHeight() > 0 ? desktopLayer.getHeight() : getEffectiveHeight();
                frame.setPrefSize(w, h);
                entry.maximized = true;
            } else {
                frame.setLayoutX(entry.prevX);
                frame.setLayoutY(entry.prevY);
                frame.setPrefSize(entry.prevW, entry.prevH);
                entry.maximized = false;
            }
            frame.toFront();
        });

        btnClose.setOnAction(e -> {
            desktopLayer.getChildren().remove(frame);
            taskBar.getChildren().remove(taskBtn);
            windows.remove(title);
            if (onClose != null) {
                onClose.run();
            }
        });

        taskBtn.setOnAction(e -> restoreOrFocus(entry));

        desktopLayer.getChildren().add(frame);
        taskBar.getChildren().add(taskBtn);
        frame.toFront();
    }

    private int getIndexOf(WindowEntry target) {
        int idx = 0;
        for (WindowEntry entry : windows.values()) {
            if (entry == target) {
                return idx;
            }
            idx++;
        }
        return 0;
    }

    private void centerUnmovedWindows() {
        int idx = 0;
        for (WindowEntry entry : windows.values()) {
            if (!entry.maximized && !entry.customPositioned) {
                positionCentered(entry, idx);
            }
            idx++;
        }
    }

    private void positionCentered(WindowEntry entry, int index) {
        double areaW = desktopLayer.getWidth() > 0 ? desktopLayer.getWidth() : getEffectiveWidth();
        double areaH = desktopLayer.getHeight() > 0 ? desktopLayer.getHeight() : getEffectiveHeight();
        double winW = entry.frame.getPrefWidth() > 0 ? entry.frame.getPrefWidth() : 480;
        double winH = entry.frame.getPrefHeight() > 0 ? entry.frame.getPrefHeight() : 580;

        double offset = index * 24.0;
        double x = Math.max(16, (areaW - winW) / 2.0 + offset);
        double y = Math.max(16, (areaH - winH) / 2.0 + offset);

        entry.frame.setLayoutX(x);
        entry.frame.setLayoutY(y);
    }

    private double getEffectiveWidth() {
        if (getWidth() > 0) return getWidth();
        if (getScene() != null && getScene().getWidth() > 0) return getScene().getWidth();
        return 1240;
    }

    private double getEffectiveHeight() {
        double totalH = getHeight() > 0 ? getHeight() : (getScene() != null && getScene().getHeight() > 0 ? getScene().getHeight() : 760);
        double barH = taskBar.getHeight() > 0 ? taskBar.getHeight() : 42;
        return Math.max(240, totalH - barH);
    }

    private void restoreOrFocus(WindowEntry entry) {
        if (entry.minimized) {
            entry.minimized = false;
            entry.frame.setVisible(true);
            entry.frame.setManaged(true);
        }
        entry.frame.toFront();
    }

    private Button createCaptionButton(String symbol) {
        Button btn = new Button(symbol);
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #F8FAFC;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 3px 8px;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }
}