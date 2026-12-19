package com.catpaint.catpaint;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class MainApp extends Application {

    private Stage primaryStage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Cat Paint 🐾 Studio");
        stage.setMinWidth(950);
        stage.setMinHeight(680);
        showMenuView();
        stage.show();
        UpdateChecker.checkForUpdates();
    }

    private void switchScene(Parent root) {
        Scene scene = new Scene(root, 1100, 750);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/modern-theme.css")).toExternalForm());
        primaryStage.setScene(scene);
    }

    public void showMenuView() {
        switchScene(new MenuView(this));
    }

    public void showPaintView() {
        switchScene(new PaintView(this));
    }

    public void showSettingsView() {
        switchScene(new SettingsView(this));
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }
}
