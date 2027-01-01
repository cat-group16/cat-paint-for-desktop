package com.catpaint.catpaint;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    private Stage primaryStage;
    private URL cssUrl;
    private boolean fullScreenEnabled = true;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.cssUrl = getClass().getResource("/modern-theme.css");

        primaryStage.setFullScreenExitHint("");
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        SplashOverlay splash = new SplashOverlay(cssUrl);
        splash.show();

        Task<Parent> startupTask = new Task<>() {
            @Override
            protected Parent call() throws Exception {
                splash.updateProgress("Caricamento tema scuro e risorse...", 0.15);
                Thread.sleep(550);

                splash.updateProgress("Inizializzazione finestre e decorazioni...", 0.38);
                Thread.sleep(650);

                splash.updateProgress("Caricamento strumenti di disegno e note...", 0.65);
                Thread.sleep(700);

                splash.updateProgress("Preparazione schermata di accesso...", 0.88);
                Thread.sleep(550);

                splash.updateProgress("Pronto!", 1.0);
                Thread.sleep(450);

                return new LoginView(MainApp.this);
            }
        };

        startupTask.setOnSucceeded(e -> {
            Parent initialRoot = startupTask.getValue();
            Stage mainStage = createViewStage(initialRoot, "Cat Paint Studio - Login", 1280, 800);
            splash.closeAndShow(mainStage);
            applyWindowMode(mainStage);
        });

        startupTask.setOnFailed(e -> {
            Stage mainStage = createViewStage(new LoginView(this), "Cat Paint Studio - Login", 1280, 800);
            splash.closeAndShow(mainStage);
            applyWindowMode(mainStage);
        });

        Thread loaderThread = new Thread(startupTask, "cat-paint-startup");
        loaderThread.setDaemon(true);
        loaderThread.start();
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void setFullScreenEnabled(boolean enabled) {
        this.fullScreenEnabled = enabled;
        if (primaryStage != null) {
            primaryStage.setFullScreen(enabled);
        }
    }

    public boolean isFullScreenEnabled() {
        return fullScreenEnabled;
    }

    public void toggleFullScreen() {
        setFullScreenEnabled(!fullScreenEnabled);
    }

    public void minimizeApp() {
        if (primaryStage != null) {
            primaryStage.setIconified(true);
        }
    }

    public void startNormalApp() {
        showMenuView();
    }

    public void showMenuView() {
        switchTo(new MenuView(this), "Cat Paint Studio - Menu", 1280, 800);
    }

    public void showPaintView() {
        switchTo(new PaintView(this), "Cat Paint Studio - Paint", 1280, 800);
    }

    public void showNotesView() {
        switchTo(new NotesView(this), "Cat Paint Studio - Notes", 1280, 800);
    }

    public void showSettingsView() {
        switchTo(new SettingsView(this), "Cat Paint Studio - Settings", 1280, 800);
    }

    public void showLoginView() {
        switchTo(new LoginView(this), "Cat Paint Studio - Login", 1280, 800);
    }

    public void showRecoveryView(String source) {
        switchTo(new LoginView(this), "Cat Paint Studio - Recovery", 1280, 800);
    }

    public void showHelpView() {
        switchTo(new HelpView(this), "Cat Paint Studio - Help", 1280, 800);
    }

    public void showTutorialView() {
        switchTo(new TutorialView(this), "Cat Paint Studio - Tutorial", 1280, 800);
    }

    public void showSetupView() {
        switchTo(new SetupView(this), "Cat Paint Studio - Setup", 1280, 800);
    }

    public void showTerminalView() {
        switchTo(new TerminalView(this), "Cat Paint Studio - Terminal", 1280, 800);
    }

    private Stage createViewStage(Parent root, String title, double width, double height) {
        Scene scene = new Scene(root, width, height);
        applyStylesheet(scene);
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        return primaryStage;
    }

    private void switchTo(Parent root, String title, double width, double height) {
        if (primaryStage == null) {
            return;
        }
        Scene currentScene = primaryStage.getScene();
        if (currentScene == null) {
            currentScene = new Scene(root, width, height);
            applyStylesheet(currentScene);
            primaryStage.setScene(currentScene);
        } else {
            currentScene.setRoot(root);
            applyStylesheet(currentScene);
        }
        primaryStage.setTitle(title);
        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
        applyWindowMode(primaryStage);
    }

    private void applyWindowMode(Stage stage) {
        if (stage == null) {
            return;
        }
        if (fullScreenEnabled) {
            stage.setFullScreen(true);
        } else {
            stage.setMaximized(true);
        }
    }

    private void applyStylesheet(Scene scene) {
        if (cssUrl != null && !scene.getStylesheets().contains(cssUrl.toExternalForm())) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}