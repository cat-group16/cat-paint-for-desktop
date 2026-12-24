package com.catpaint.catpaint;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage primaryStage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Cat Paint 🐾 Studio");
        stage.setMinWidth(1150);
        stage.setMinHeight(700);

        if (LanguageManager.isFirstRun()) {
            showSetupView();
        } else {
            showMenuView();
        }

        stage.show();
        UpdateChecker.checkForUpdates();
    }

    private void switchScene(Parent root) {
        Scene scene = new Scene(root, 1240, 760);
        java.net.URL cssUrl = getClass().getResource("/modern-theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        primaryStage.setScene(scene);
    }

    public void showSetupView() {
        switchScene(new SetupView(this));
    }

    public void showMenuView() {
        switchScene(new MenuView(this));
    }

    public void showPaintView() {
        switchScene(new PaintView(this));
    }

    public void showNotesView() {
        switchScene(new NotesView(this));
    }

    public void showSettingsView() {
        switchScene(new SettingsView(this));
    }

    public void showTerminalView() {
        switchScene(new TerminalView(this));
    }


    public Stage getPrimaryStage() {
        return primaryStage;
    }
}
