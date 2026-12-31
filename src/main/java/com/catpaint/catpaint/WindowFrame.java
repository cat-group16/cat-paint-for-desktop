package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;

import java.util.function.Consumer;

public class WindowFrame extends BorderPane {

    private double dragOffsetX;
    private double dragOffsetY;

    private double resizeStartX;
    private double resizeStartY;
    private double startWidth;
    private double startHeight;

    private boolean maximized = false;
    private boolean minimized = false;

    private double prevTranslateX;
    private double prevTranslateY;
    private double prevPrefWidth;
    private double prevPrefHeight;

    private final StackPane contentHolder = new StackPane();
    private final HBox bottomBar = new HBox();
    private final Label resizeGrip = new Label("◢");
    private final Consumer<Boolean> onMinimizeChange;

    public WindowFrame(String titleText, Node content, double width, double height, Runnable onClose) {
        this(titleText, content, width, height, onClose, null);
    }

    public WindowFrame(String titleText, Node content, double width, double height, Runnable onClose, Consumer<Boolean> onMinimizeChange) {
        this.onMinimizeChange = onMinimizeChange;
        getStyleClass().add("win-frame");
        setPrefSize(width, height);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        HBox titleBar = new HBox(8);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.getStyleClass().add("win-titlebar");

        Label titleLabel = new Label(titleText);
        titleLabel.getStyleClass().add("win-title-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnMin = new Button("—");
        btnMin.getStyleClass().add("win-btn");
        btnMin.setOnAction(e -> toggleMinimize());

        Button btnMax = new Button("□");
        btnMax.getStyleClass().add("win-btn");
        btnMax.setOnAction(e -> toggleMaximize());

        Button btnClose = new Button("✕");
        btnClose.getStyleClass().addAll("win-btn", "win-btn-close");
        btnClose.setOnAction(e -> {
            if (onClose != null) {
                onClose.run();
            } else {
                setVisible(false);
                setManaged(false);
            }
        });

        titleBar.getChildren().addAll(titleLabel, spacer, btnMin, btnMax, btnClose);

        titleBar.setOnMouseClicked((MouseEvent e) -> {
            if (e.getClickCount() == 2) {
                toggleMaximize();
            }
        });

        titleBar.setOnMousePressed((MouseEvent e) -> {
            if (!maximized) {
                dragOffsetX = e.getSceneX() - getTranslateX();
                dragOffsetY = e.getSceneY() - getTranslateY();
            }
            toFront();
        });

        titleBar.setOnMouseDragged((MouseEvent e) -> {
            if (!maximized) {
                setTranslateX(e.getSceneX() - dragOffsetX);
                setTranslateY(e.getSceneY() - dragOffsetY);
            }
        });

        contentHolder.getStyleClass().add("win-content");
        contentHolder.setPadding(new Insets(10));
        contentHolder.getChildren().add(content);

        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(0, 6, 4, 6));
        resizeGrip.getStyleClass().add("win-resize-grip");
        bottomBar.getChildren().add(resizeGrip);

        resizeGrip.setOnMousePressed((MouseEvent e) -> {
            if (!maximized && !minimized) {
                resizeStartX = e.getScreenX();
                resizeStartY = e.getScreenY();
                startWidth = getPrefWidth();
                startHeight = getPrefHeight();
                e.consume();
            }
        });

        resizeGrip.setOnMouseDragged((MouseEvent e) -> {
            if (!maximized && !minimized) {
                double newW = Math.max(360, startWidth + (e.getScreenX() - resizeStartX));
                double newH = Math.max(220, startHeight + (e.getScreenY() - resizeStartY));
                setPrefSize(newW, newH);
                e.consume();
            }
        });

        setTop(titleBar);
        setCenter(contentHolder);
        setBottom(bottomBar);

        setOnMousePressed(e -> toFront());
    }

    public boolean isMinimized() {
        return minimized;
    }

    public void toggleMinimize() {
        if (maximized) return;
        minimized = !minimized;
        contentHolder.setVisible(!minimized);
        contentHolder.setManaged(!minimized);
        bottomBar.setVisible(!minimized);
        bottomBar.setManaged(!minimized);
        if (minimized) {
            prevPrefHeight = getPrefHeight();
            setPrefHeight(42);
        } else {
            setPrefHeight(prevPrefHeight > 0 ? prevPrefHeight : 480);
        }
        if (onMinimizeChange != null) {
            onMinimizeChange.accept(minimized);
        }
    }

    public void toggleMaximize() {
        if (minimized) {
            toggleMinimize();
        }
        if (!maximized) {
            prevTranslateX = getTranslateX();
            prevTranslateY = getTranslateY();
            prevPrefWidth = getPrefWidth();
            prevPrefHeight = getPrefHeight();

            setTranslateX(0);
            setTranslateY(0);
            setPrefSize(1160, 660);
            maximized = true;
        } else {
            setTranslateX(prevTranslateX);
            setTranslateY(prevTranslateY);
            setPrefSize(prevPrefWidth, prevPrefHeight);
            maximized = false;
        }
    }
}