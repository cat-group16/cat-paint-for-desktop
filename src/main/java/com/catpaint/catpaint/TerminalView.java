package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public class TerminalView extends BorderPane {

    private final MainApp app;
    private final boolean recoveryMode;
    private final String bootReason;

    private final TextArea outputArea;
    private final TextField inputField;
    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);

    private final List<String> commandHistory = new ArrayList<>();
    private int historyIndex = -1;

    public TerminalView(MainApp app) {
        this(app, false, null);
    }

    public TerminalView(MainApp app, boolean recoveryMode, String bootReason) {
        this.app = app;
        this.recoveryMode = recoveryMode;
        this.bootReason = bootReason;

        this.outputArea = new TextArea();
        this.inputField = new TextField();

        buildUI();
        printWelcomeBanner();
    }

    private void buildUI() {
        String bgColor = recoveryMode ? "#0a0a0a" : "#1e1e2e";
        String fgColor = recoveryMode ? "#00ff66" : "#cdd6f4";
        String accentColor = recoveryMode ? "#ffaa00" : "#89b4fa";

        setStyle("-fx-background-color: " + bgColor + "; -fx-font-family: 'Consolas', 'Monospaced', monospace;");
        setPadding(new Insets(15));

        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 10, 0));

        Label titleLabel = new Label(recoveryMode
                ? LanguageManager.t("rec_title")
                : LanguageManager.t("term_title") + " (" + UpdateChecker.CURRENT_VERSION + ")");
        titleLabel.setStyle("-fx-text-fill: " + accentColor + "; -fx-font-size: 16px; -fx-font-weight: bold;");

        Button backBtn = new Button(recoveryMode ? LanguageManager.t("rec_reboot_btn") : LanguageManager.t("back_menu"));
        backBtn.setStyle("-fx-background-color: #313244; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 5 12;");
        backBtn.setOnAction(e -> {
            if (recoveryMode) {
                attemptNormalBoot();
            } else {
                app.showMenuView();
            }
        });

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(titleLabel, spacer, backBtn);
        setTop(topBar);

        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.setStyle(
                "-fx-control-inner-background: " + bgColor + ";" +
                        "-fx-background-color: " + bgColor + ";" +
                        "-fx-text-fill: " + fgColor + ";" +
                        "-fx-font-family: 'Consolas', 'Monospaced', monospace;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: #333333;"
        );
        setCenter(outputArea);

        HBox bottomBar = new HBox(10);
        bottomBar.setAlignment(Pos.CENTER_LEFT);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        String userPrompt = UserManager.hasAnyEnabledUser()
                ? UserManager.getActiveUser() + "$"
                : "$";
        Label promptLabel = new Label(recoveryMode ? "RECOVERY>" : userPrompt);
        promptLabel.setStyle("-fx-text-fill: " + accentColor + "; -fx-font-size: 15px; -fx-font-weight: bold;");

        inputField.setPromptText(LanguageManager.t("term_prompt"));
        inputField.setStyle(
                "-fx-background-color: #181825;" +
                        "-fx-text-fill: " + fgColor + ";" +
                        "-fx-font-family: 'Consolas', 'Monospaced', monospace;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: " + accentColor + ";"
        );
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button runBtn = new Button(LanguageManager.t("term_run"));
        runBtn.setStyle("-fx-background-color: #313244; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 6 14;");
        runBtn.setOnAction(e -> handleInput());

        inputField.setOnAction(e -> handleInput());

        inputField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.UP && !commandHistory.isEmpty()) {
                if (historyIndex > 0) historyIndex--;
                inputField.setText(commandHistory.get(historyIndex));
                inputField.positionCaret(inputField.getText().length());
            } else if (e.getCode() == KeyCode.DOWN && !commandHistory.isEmpty()) {
                if (historyIndex < commandHistory.size() - 1) {
                    historyIndex++;
                    inputField.setText(commandHistory.get(historyIndex));
                } else {
                    historyIndex = commandHistory.size();
                    inputField.clear();
                }
            }
        });

        bottomBar.getChildren().addAll(promptLabel, inputField, runBtn);
        setBottom(bottomBar);

        Platform.runLater(inputField::requestFocus);
    }

    private void printWelcomeBanner() {
        if (recoveryMode) {
            println("=================================================================");
            println("   " + LanguageManager.t("rec_banner_title"));
            println("=================================================================");
            if (bootReason != null && !bootReason.isEmpty()) {
                println(LanguageManager.t("rec_reason") + " " + bootReason);
            }
            println(LanguageManager.t("rec_banner_sub") + "\n");
        } else {
            String activeInfo = UserManager.hasAnyEnabledUser()
                    ? " - User: " + UserManager.getActiveUser()
                    : "";
            println("Cat Paint Studio Terminal [" + UpdateChecker.CURRENT_VERSION + "]" + activeInfo);
            println(LanguageManager.t("term_welcome") + "\n");
        }
    }

    private void handleInput() {
        String rawInput = inputField.getText().trim();
        inputField.clear();

        if (rawInput.isEmpty()) return;

        commandHistory.add(rawInput);
        historyIndex = commandHistory.size();

        String prefix = recoveryMode
                ? "RECOVERY> "
                : (UserManager.hasAnyEnabledUser() ? UserManager.getActiveUser() + "$ " : "$ ");
        println(prefix + rawInput);
        executeCommand(rawInput);
    }

    private void executeCommand(String rawInput) {
        String[] parts = rawInput.split("\\s+");
        String cmd = parts[0].toLowerCase();

        if (recoveryMode) {
            handleRecoveryCommands(cmd, parts);
        } else {
            handleStandardCommands(cmd, parts);
        }
    }

    private void handleRecoveryCommands(String cmd, String[] parts) {
        switch (cmd) {
            case "help" -> {
                println(LanguageManager.t("rec_help"));
                println("  users                        - List all users and their status");
                println("  user enable <name>           - Enable a specific user");
                println("  user disable <name>          - Disable a specific user");
                println("  user set-pass <name> <pass>  - Set or change password for a user");
                println("  user reset-pass <name>       - Remove password from a user");
                println("  user del <name>              - Delete a user");
            }
            case "diag" -> runDiagnostics();
            case "users" -> listUsers();
            case "user" -> handleUserCommand(parts, true);
            case "fix-xmas" -> {
                try {
                    prefs.putBoolean(SettingsView.KEY_XMAS_MODE, false);
                    println(LanguageManager.t("rec_fix_xmas_ok"));
                } catch (Exception e) {
                    println("[ERROR] " + e.getMessage());
                }
            }
            case "fix-lang" -> {
                try {
                    LanguageManager.setLanguage("en");
                    println(LanguageManager.t("rec_fix_lang_ok"));
                    app.showRecoveryView(bootReason);
                } catch (Exception e) {
                    println("[ERROR] " + e.getMessage());
                }
            }
            case "reset-hard" -> {
                try {
                    LanguageManager.resetApp();
                    prefs.clear();
                    println(LanguageManager.t("rec_reset_ok"));
                } catch (Exception e) {
                    println("[ERROR] " + e.getMessage());
                }
            }
            case "boot" -> attemptNormalBoot();
            case "clear" -> outputArea.clear();
            case "exit" -> {
                Platform.exit();
                System.exit(0);
            }
            default -> println(LanguageManager.t("rec_unknown") + " " + cmd);
        }
    }

    private void handleStandardCommands(String cmd, String[] parts) {
        switch (cmd) {
            case "help" -> {
                println(LanguageManager.t("term_help"));
                println("  users                        - List all users and their status");
                println("  user add <name> [pass]       - Add a new user");
                println("  user enable <name>           - Enable a specific user");
                println("  user disable <name>          - Disable a specific user");
                println("  user set-pass <name> <pass>  - Set or change user password");
                println("  user del <name>              - Remove a user");
                println("  user switch  [pass]    - Switch active user");
            }
            case "version" -> println("Cat Paint Studio " + UpdateChecker.CURRENT_VERSION + " (Java " + System.getProperty("java.version") + ")");
            case "users" -> listUsers();
            case "user" -> handleUserCommand(parts, false);
            case "lang" -> {
                if (parts.length < 2) {
                    println("Usage: lang <en|it|es|fr|de|pt|ja|ko>");
                } else {
                    LanguageManager.setLanguage(parts[1].toLowerCase());
                    app.showTerminalView();
                }
            }
            case "xmas" -> {
                if (parts.length < 2) {
                    println("Usage: xmas <on|off>");
                } else {
                    boolean active = parts[1].equalsIgnoreCase("on");
                    prefs.putBoolean(SettingsView.KEY_XMAS_MODE, active);
                    println("Xmas Mode: " + (active ? "ON" : "OFF"));
                }
            }
            case "draw" -> app.showPaintView();
            case "notes" -> app.showNotesView();
            case "update" -> UpdateChecker.checkForUpdates(true);
            case "recovery" -> app.showRecoveryView(LanguageManager.t("rec_reason_term"));
            case "reset" -> {
                LanguageManager.resetApp();
                app.showSetupView();
            }
            case "clear" -> outputArea.clear();
            default -> println(LanguageManager.t("term_unknown") + " " + cmd);
        }
    }
    private void listUsers() {
        String active = UserManager.getActiveUser();
        println("--- USER PROFILES ---");
        var users = UserManager.getUsers();
        if (users.isEmpty()) {
            println("  (No users created yet)");
            return;
        }
        for (Object obj : users) {
            String u = String.valueOf(obj);
            boolean enabled = UserManager.isUserEnabled(u);
            String state = enabled ? "[ENABLED]" : "[DISABLED]";
            String lock = UserManager.hasPassword(u) ? "[LOCKED]" : "[OPEN]";
            String marker = (enabled && u.equals(active)) ? " * (active)" : "";
            println(" - " + u + " " + state + " " + lock + marker);
        }
    }
    private void handleUserCommand(String[] parts, boolean isRecovery) {
        if (parts.length < 3) {
            println("Usage: user <add|enable|disable|del|switch|set-pass|reset-pass>  [password]");
            return;
        }
        String action = parts[1].toLowerCase();
        String target = parts[2];
        switch (action) {
            case "add" -> {
                String pass = parts.length >= 4 ? parts[3] : "";
                if (UserManager.addUser(target, pass, true)) {
                    println("[OK] User '" + target + "' created and enabled.");
                } else {
                    println("[ERROR] Invalid or existing username.");
                }
            }
            case "enable" -> {
                if (!UserManager.getUsers().contains(target)) {
                    println("[ERROR] User not found: " + target);
                } else {
                    UserManager.setUserEnabled(target, true);
                    println("[OK] User '" + target + "' is now ENABLED.");
                }
            }
            case "disable" -> {
                if (!UserManager.getUsers().contains(target)) {
                    println("[ERROR] User not found: " + target);
                } else {
                    UserManager.setUserEnabled(target, false);
                    println("[OK] User '" + target + "' is now DISABLED.");
                }
            }
            case "del" -> {
                if (UserManager.removeUser(target)) {
                    println("[OK] User '" + target + "' removed.");
                } else {
                    println("[ERROR] Cannot remove user (not found or last remaining user).");
                }
            }
            case "switch" -> {
                if (!UserManager.getUsers().contains(target)) {
                    println("[ERROR] User not found: " + target);
                } else if (!UserManager.isUserEnabled(target)) {
                    println("[ERROR] User '" + target + "' is DISABLED. Enable it first with: user enable " + target);
                } else if (!isRecovery && UserManager.hasPassword(target)) {
                    String pass = parts.length >= 4 ? parts[3] : "";
                    if (UserManager.checkPassword(target, pass)) {
                        UserManager.setActiveUser(target);
                        println("[OK] Switched to user: " + target);
                    } else {
                        println("[ERROR] Password required or incorrect. Usage: user switch  ");
                    }
                } else {
                    UserManager.setActiveUser(target);
                    println("[OK] Switched to user: " + target);
                }
            }
            case "set-pass" -> {
                if (!UserManager.getUsers().contains(target)) {
                    println("[ERROR] User not found: " + target);
                } else if (parts.length < 4) {
                    println("Usage: user set-pass  <new_password>");
                } else {
                    UserManager.setPassword(target, parts[3]);
                    println("[OK] Password updated for user '" + target + "'.");
                }
            }
            case "reset-pass" -> {
                if (!isRecovery) {
                    println("[ERROR] 'reset-pass' is only available in Recovery Mode.");
                } else if (UserManager.getUsers().contains(target)) {
                    UserManager.setPassword(target, "");
                    println("[OK] Password removed for user '" + target + "'.");
                } else {
                    println("[ERROR] User not found: " + target);
                }
            }
            default -> println("Unknown user action: " + action);
        }
    }
    private void runDiagnostics() {
        println("--- SYSTEM DIAGNOSTICS ---");
        println("OS:           " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")");
        println("Java Version: " + System.getProperty("java.version"));
        long freeMem = Runtime.getRuntime().freeMemory() / (1024 * 1024);
        long totalMem = Runtime.getRuntime().totalMemory() / (1024 * 1024);
        println("JVM Memory:   " + freeMem + " MB free / " + totalMem + " MB allocated");
        boolean cssOk = getClass().getResource("/modern-theme.css") != null;
        println("CSS Resource: " + (cssOk ? "[OK] /modern-theme.css" : "[ERROR] /modern-theme.css MISSING!"));
        try {
            println("First Run:    " + LanguageManager.isFirstRun());
            println("Active User:  " + UserManager.getActiveUser() + " (Total: " + UserManager.getUsers().size() + ")");
            println("Language:     " + LanguageManager.getLanguage());
            println("Xmas Mode:    " + prefs.getBoolean(SettingsView.KEY_XMAS_MODE, true));
            println("Dev Mode:     " + prefs.getBoolean(SettingsView.KEY_DEV_MODE, false));
        } catch (Exception e) {
            println("[ERROR] Preferences: " + e.getMessage());
        }
        println("--------------------------");
    }
    private void attemptNormalBoot() {
        println(LanguageManager.t("rec_booting"));
        try {
            app.startNormalApp();
        } catch (Throwable e) {
            println(LanguageManager.t("rec_boot_fail") + " " + e.getMessage());
            println(LanguageManager.t("rec_boot_hint"));
        }
    }
    private void println(String text) {
        outputArea.appendText(text + "\n");
    }
}