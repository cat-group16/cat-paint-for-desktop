package com.catpaint.catpaint;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;

public class MainApp extends Application {

    private Stage primaryStage;
    private Scene mainScene;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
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

        if (mainScene == null) {
            mainScene = new Scene(initialRoot, 1240, 760);
        } else {
            mainScene.setRoot(initialRoot);
        }

        mainScene.getStylesheets().clear();
        URL cssUrl = getClass().getResource("/modern-theme.css");
        if (cssUrl != null) {
            mainScene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            throw new RuntimeException("File /modern-theme.css non trovato!");
        }

        mainScene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F8) {
                showRecoveryView(LanguageManager.t("rec_reason_f8"));
            }
        });

        primaryStage.setTitle("Cat Paint Studio");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void showSetupView() {
        mainScene.setRoot(new SetupView(this));
    }

    public void showLoginView() {
        mainScene.setRoot(new LoginView(this));
    }

    public void showMenuView() {
        mainScene.setRoot(new MenuView(this));
    }

    public void showPaintView() {
        mainScene.setRoot(new PaintView(this));
    }

    public void showNotesView() {
        mainScene.setRoot(new NotesView(this));
    }

    public void showSettingsView() {
        mainScene.setRoot(new SettingsView(this));
    }

    public void showTerminalView() {
        mainScene.setRoot(new TerminalView(this));
    }

    public void showRecoveryView(String bootReason) {
        TerminalView recoveryTerminal = new TerminalView(this, true, bootReason);
        if (mainScene == null) {
            mainScene = new Scene(recoveryTerminal, 1240, 760);
        } else {
            mainScene.getStylesheets().clear();
            mainScene.setRoot(recoveryTerminal);
        }
        primaryStage.setTitle("Cat Paint Studio - [RECOVERY MODE]");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
