package com.catpaint.catpaint;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;

public class MainApp extends Application {

    private Stage primaryStage;
    private Scene mainScene;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        configureFullScreen(this.primaryStage);

        List<String> args = getParameters().getRaw();
        boolean forceRecovery = args != null && args.contains("--recovery");

        if (forceRecovery) {
            showRecoveryView(LanguageManager.t("rec_reason_cli"));
            return;
        }

        try {
            startNormalApp();
        } catch (Throwable e) {
            showRecoveryView(LanguageManager.t("rec_reason_crash") + " " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    private void configureFullScreen(Stage stage) {
        stage.setFullScreen(true);
        stage.setFullScreenExitHint(LanguageManager.t("fullscreen_hint"));
    }

    private void attachSceneShortcuts(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.F8) {
                showRecoveryView(LanguageManager.t("rec_reason_f8"));
                event.consume();
            } else if (event.getCode() == KeyCode.F11) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
                event.consume();
            }
        });
    }

    private void ensureThemeApplied(Scene scene) {
        if (scene == null) return;
        URL cssUrl = getClass().getResource("/modern-theme.css");
        if (cssUrl == null) {
            throw new RuntimeException("File /modern-theme.css non trovato!");
        }
        String externalForm = cssUrl.toExternalForm();
        if (!scene.getStylesheets().contains(externalForm)) {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(externalForm);
        }
    }

    private void setRootWithTheme(Parent root) {
        if (mainScene == null) {
            mainScene = new Scene(root, 1240, 760);
            attachSceneShortcuts(mainScene);
        } else {
            mainScene.setRoot(root);
        }
        ensureThemeApplied(mainScene);
    }

    public void startNormalApp() {
        Parent initialRoot;
        String activeUser = UserManager.getActiveUser();
        if (LanguageManager.isFirstRun() || !UserManager.hasAnyUser()) {
            initialRoot = new SetupView(this);
        } else if (UserManager.hasAnyEnabledUser() && UserManager.isUserEnabled(activeUser) && UserManager.hasPassword(activeUser)) {
            initialRoot = new LoginView(this);
        } else {
            initialRoot = new MenuView(this);
        }

        setRootWithTheme(initialRoot);

        primaryStage.setTitle("Cat Paint Studio");
        primaryStage.setScene(mainScene);
        configureFullScreen(primaryStage);
        primaryStage.show();
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void minimizeApp() {
        if (primaryStage != null) {
            primaryStage.setIconified(true);
        }
    }

    public void showSetupView() {
        setRootWithTheme(new SetupView(this));
    }

    public void showLoginView() {
        setRootWithTheme(new LoginView(this));
    }

    public void showMenuView() {
        setRootWithTheme(new MenuView(this));
    }

    public void showTutorialView() {
        DesktopWindowHost host = new DesktopWindowHost();
        host.openWindow("🐱 " + LanguageManager.t("help_open_tutorial"), new TutorialView(this), 620, 560, this::showMenuView);
        host.attachStartMenu(this);
        setRootWithTheme(host);
    }

    public void showHelpView() {
        DesktopWindowHost host = new DesktopWindowHost();
        host.openWindow(LanguageManager.t("help_title"), new HelpView(this), 700, 540, this::showMenuView);
        host.attachStartMenu(this);
        setRootWithTheme(host);
    }

    public void showPaintView() {
        setRootWithTheme(new PaintView(this));
    }

    public void showNotesView() {
        setRootWithTheme(new NotesView(this));
    }

    public void showSettingsView() {
        setRootWithTheme(new SettingsView(this));
    }

    public void showTerminalView() {
        setRootWithTheme(new TerminalView(this));
    }

    public void showRecoveryView(String bootReason) {
        TerminalView recoveryTerminal = new TerminalView(this, true, bootReason);
        setRootWithTheme(recoveryTerminal);
        primaryStage.setTitle("Cat Paint Studio - [RECOVERY MODE]");
        primaryStage.setScene(mainScene);
        configureFullScreen(primaryStage);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}