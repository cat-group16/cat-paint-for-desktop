package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.prefs.Preferences;

public class SettingsView extends VBox {

    public static final String KEY_DEV_MODE = "developer_mode";
    public static final String KEY_CAT_LAYOUT = "cat_layout_enabled";
    public static final String KEY_XMAS_MODE = "christmas_mode_enabled";

    private static final String DARK_BTN_STYLE =
            "-fx-background-color: #0F172A;" +
                    "-fx-text-fill: #F8FAFC;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: 600;" +
                    "-fx-padding: 8px 14px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                    "-fx-border-radius: 12px;" +
                    "-fx-cursor: hand;";

    private static final String ACCENT_BTN_STYLE =
            "-fx-background-color: rgba(56, 189, 248, 0.22);" +
                    "-fx-text-fill: #E0F2FE;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 8px 14px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-border-color: rgba(56, 189, 248, 0.55);" +
                    "-fx-border-radius: 12px;" +
                    "-fx-cursor: hand;";

    private static final String DANGER_BTN_STYLE =
            "-fx-background-color: rgba(239, 68, 68, 0.24);" +
                    "-fx-text-fill: #FCA5A5;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 8px 14px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-border-color: rgba(239, 68, 68, 0.50);" +
                    "-fx-border-radius: 12px;" +
                    "-fx-cursor: hand;";

    private static final String DARK_COMBO_STYLE =
            "-fx-background-color: #0F172A;" +
                    "-fx-mark-color: #F8FAFC;" +
                    "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                    "-fx-border-radius: 10px;" +
                    "-fx-background-radius: 10px;";

    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
    private int devClickCount = 0;

    public SettingsView(MainApp app) {
        setSpacing(18);
        setPadding(new Insets(28, 60, 28, 60));
        setAlignment(Pos.TOP_LEFT);
        getStyleClass().add("menu-container");
        setStyle("-fx-background-color: linear-gradient(to bottom right, #0F172A, #1E1B4B);");

        Button btnBack = new Button(LanguageManager.t("back_menu"));
        btnBack.getStyleClass().add("tool-btn");
        btnBack.setStyle(DARK_BTN_STYLE);
        btnBack.setOnAction(e -> app.showMenuView());

        Label title = new Label(LanguageManager.t("settings_title"));
        title.getStyleClass().add("app-title");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        VBox infoCard = new VBox(12);
        infoCard.getStyleClass().add("settings-card");
        infoCard.setStyle("-fx-background-color: #1E293B; -fx-background-radius: 18px; -fx-padding: 24px; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 18px;");
        infoCard.setMaxWidth(680);

        Label versionLabel = new Label("Cat Paint Studio • Versione " + UpdateChecker.CURRENT_VERSION + " Desktop");
        versionLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC; -fx-cursor: hand;");
        Label hintLabel = new Label("Clicca 7 volte sul titolo sopra per le opzioni sviluppatore");
        hintLabel.getStyleClass().add("app-subtitle");
        hintLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #94A3B8;");

        Label langLabel = new Label(LanguageManager.t("lang_label"));
        langLabel.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 14px; -fx-font-weight: bold;");

        ComboBox<String> langCombo = new ComboBox<>();
        langCombo.getItems().addAll("English", "Italiano", "Español", "Français", "Deutsch", "Português", "日本語", "한국어");
        langCombo.setValue(LanguageManager.getLanguageName(LanguageManager.getLanguage()));
        styleDarkComboBox(langCombo);

        langCombo.setOnAction(e -> {
            LanguageManager.setLanguage(LanguageManager.getLanguageCode(langCombo.getValue()));
            app.showSettingsView();
        });

        HBox langBox = new HBox(12, langLabel, langCombo);
        langBox.setAlignment(Pos.CENTER_LEFT);

        CheckBox switchXmas = new CheckBox("Decorazioni di Natale (Neve, Luci e Timbri) 🎄🎁");
        switchXmas.setSelected(prefs.getBoolean(KEY_XMAS_MODE, true));
        switchXmas.setStyle("-fx-text-fill: #E2E8F0;");
        switchXmas.setOnAction(e -> prefs.putBoolean(KEY_XMAS_MODE, switchXmas.isSelected()));

        Button btnCheckUpdate = new Button(LanguageManager.t("check_update"));
        btnCheckUpdate.getStyleClass().add("tool-btn");
        btnCheckUpdate.setStyle(DARK_BTN_STYLE);
        btnCheckUpdate.setOnAction(e -> UpdateChecker.checkForUpdates(true));

        Button btnReset = new Button(LanguageManager.t("reset_btn"));
        btnReset.getStyleClass().add("btn-exit-small");
        btnReset.setStyle(DANGER_BTN_STYLE);
        btnReset.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle(LanguageManager.t("reset_title"));
            confirm.setHeaderText(LanguageManager.t("reset_header"));
            confirm.setContentText(LanguageManager.t("reset_content"));
            confirm.showAndWait().ifPresent(res -> {
                if (res == ButtonType.OK) {
                    LanguageManager.resetApp();
                    app.showSetupView();
                }
            });
        });

        HBox actionButtons = new HBox(12, btnCheckUpdate, btnReset);
        actionButtons.setAlignment(Pos.CENTER_LEFT);

        infoCard.getChildren().addAll(versionLabel, hintLabel, langBox, switchXmas, actionButtons);

        VBox usersCard = new VBox(12);
        usersCard.getStyleClass().add("settings-card");
        usersCard.setStyle("-fx-background-color: #1E293B; -fx-background-radius: 18px; -fx-padding: 24px; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 18px;");
        usersCard.setMaxWidth(680);

        Label usersTitle = new Label(LanguageManager.t("users_title"));
        usersTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        ComboBox<String> usersCombo = new ComboBox<>();
        usersCombo.getItems().addAll(UserManager.getUsers());
        if (UserManager.hasAnyUser()) {
            usersCombo.setValue(UserManager.getActiveUser());
        }
        styleDarkComboBox(usersCombo);

        CheckBox checkUserEnabled = new CheckBox(LanguageManager.t("users_enable_toggle"));
        checkUserEnabled.setStyle("-fx-text-fill: #E2E8F0;");
        if (usersCombo.getValue() != null) {
            checkUserEnabled.setSelected(UserManager.isUserEnabled(usersCombo.getValue()));
        }

        usersCombo.setOnAction(e -> {
            String sel = usersCombo.getValue();
            if (sel != null) {
                checkUserEnabled.setSelected(UserManager.isUserEnabled(sel));
            }
        });

        checkUserEnabled.setOnAction(e -> {
            String sel = usersCombo.getValue();
            if (sel != null) {
                UserManager.setUserEnabled(sel, checkUserEnabled.isSelected());
                app.showSettingsView();
            }
        });

        Button btnSwitchUser = new Button(LanguageManager.t("users_switch_btn"));
        btnSwitchUser.getStyleClass().add("tool-btn");
        btnSwitchUser.setStyle(DARK_BTN_STYLE);
        btnSwitchUser.setOnAction(e -> {
            String target = usersCombo.getValue();
            if (target == null || !UserManager.isUserEnabled(target)) return;
            if (UserManager.hasPassword(target)) {
                if (askAndVerifyPassword(target, LanguageManager.t("users_pass_login_hdr") + " " + target)) {
                    UserManager.setActiveUser(target);
                    app.showSettingsView();
                }
            } else {
                UserManager.setActiveUser(target);
                app.showSettingsView();
            }
        });

        Button btnChangePass = new Button(LanguageManager.t("users_change_pass_btn"));
        btnChangePass.getStyleClass().add("tool-btn");
        btnChangePass.setStyle(DARK_BTN_STYLE);
        btnChangePass.setOnAction(e -> {
            String target = usersCombo.getValue();
            if (target == null) return;
            if (UserManager.hasPassword(target)) {
                if (!askAndVerifyPassword(target, LanguageManager.t("users_pass_old_hdr") + " " + target)) {
                    return;
                }
            }
            askAndSetNewPassword(target);
        });

        Button btnRemoveUser = new Button(LanguageManager.t("users_remove_btn"));
        btnRemoveUser.getStyleClass().add("btn-exit-small");
        btnRemoveUser.setStyle(DANGER_BTN_STYLE);
        btnRemoveUser.setOnAction(e -> {
            String target = usersCombo.getValue();
            if (target == null) return;
            if (UserManager.getUsers().size() <= 1) {
                showInfoAlert(LanguageManager.t("users_last_err"));
                return;
            }
            if (UserManager.hasPassword(target)) {
                if (!askAndVerifyPassword(target, LanguageManager.t("users_pass_del_hdr") + " " + target)) {
                    return;
                }
            }
            if (UserManager.removeUser(target)) {
                app.showSettingsView();
            }
        });

        HBox manageUserRow = new HBox(10, usersCombo, checkUserEnabled, btnSwitchUser, btnChangePass, btnRemoveUser);
        manageUserRow.setAlignment(Pos.CENTER_LEFT);

        TextField newUserField = new TextField();
        newUserField.setPromptText(LanguageManager.t("users_new_prompt"));
        newUserField.setPrefWidth(180);
        newUserField.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-prompt-text-fill: #94A3B8; -fx-background-radius: 10px; -fx-border-color: rgba(255, 255, 255, 0.14); -fx-border-radius: 10px;");

        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText(LanguageManager.t("users_pass_prompt"));
        newPassField.setPrefWidth(180);
        newPassField.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #F8FAFC; -fx-prompt-text-fill: #94A3B8; -fx-background-radius: 10px; -fx-border-color: rgba(255, 255, 255, 0.14); -fx-border-radius: 10px;");

        Button btnAddUser = new Button(LanguageManager.t("users_add_btn"));
        btnAddUser.getStyleClass().add("tool-btn-active");
        btnAddUser.setStyle(ACCENT_BTN_STYLE);
        btnAddUser.setOnAction(e -> {
            String name = newUserField.getText();
            String pass = newPassField.getText();
            if (UserManager.addUser(name, pass, true)) {
                app.showSettingsView();
            } else {
                showInfoAlert(LanguageManager.t("users_invalid_err"));
            }
        });

        HBox addUserRow = new HBox(10, newUserField, newPassField, btnAddUser);
        addUserRow.setAlignment(Pos.CENTER_LEFT);

        usersCard.getChildren().addAll(usersTitle, manageUserRow, addUserRow);

        VBox devCard = new VBox(12);
        devCard.getStyleClass().add("settings-card");
        devCard.setStyle("-fx-background-color: #1E293B; -fx-background-radius: 18px; -fx-padding: 24px; -fx-border-color: rgba(255, 255, 255, 0.08); -fx-border-radius: 18px;");
        devCard.setMaxWidth(680);

        Label devTitle = new Label("🐱 Opzioni Sviluppatore");
        devTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #38BDF8;");

        CheckBox switchCatLayout = new CheckBox("Mostra decorazioni gatto nella barra di stato 🐾");
        switchCatLayout.setSelected(prefs.getBoolean(KEY_CAT_LAYOUT, true));
        switchCatLayout.setStyle("-fx-text-fill: #E2E8F0;");
        switchCatLayout.setOnAction(e -> prefs.putBoolean(KEY_CAT_LAYOUT, switchCatLayout.isSelected()));

        Button btnOpenTerminal = new Button(LanguageManager.t("open_term"));
        btnOpenTerminal.getStyleClass().add("tool-btn-active");
        btnOpenTerminal.setStyle(ACCENT_BTN_STYLE);
        btnOpenTerminal.setOnAction(e -> app.showTerminalView());

        Button btnDisableDev = new Button("Disattiva modalità sviluppatore");
        btnDisableDev.getStyleClass().add("tool-btn");
        btnDisableDev.setStyle(DARK_BTN_STYLE);
        btnDisableDev.setOnAction(e -> {
            prefs.putBoolean(KEY_DEV_MODE, false);
            devClickCount = 0;
            devCard.setVisible(false);
            devCard.setManaged(false);
        });

        HBox devButtons = new HBox(12, btnOpenTerminal, btnDisableDev);
        devButtons.setAlignment(Pos.CENTER_LEFT);

        devCard.getChildren().addAll(devTitle, switchCatLayout, devButtons);
        boolean isDev = prefs.getBoolean(KEY_DEV_MODE, false);
        devCard.setVisible(isDev);
        devCard.setManaged(isDev);

        versionLabel.setOnMouseClicked(e -> {
            if (prefs.getBoolean(KEY_DEV_MODE, false)) return;
            devClickCount++;
            if (devClickCount >= 7) {
                prefs.putBoolean(KEY_DEV_MODE, true);
                devCard.setVisible(true);
                devCard.setManaged(true);
                showInfoAlert("Ora sei uno sviluppatore! 🐱");
            }
        });

        getChildren().addAll(btnBack, title, infoCard, usersCard, devCard);
    }

    private <T> void styleDarkComboBox(ComboBox<T> combo) {
        combo.setStyle(DARK_COMBO_STYLE);
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setStyle("-fx-text-fill: #F8FAFC; -fx-background-color: transparent;");
            }
        });
        combo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setStyle("-fx-text-fill: #F8FAFC; -fx-background-color: #0F172A;");
            }
        });
    }

    private void askAndSetNewPassword(String username) {
        var dialog = new Dialog<String>();
        dialog.setTitle(LanguageManager.t("users_change_pass_btn"));
        dialog.setHeaderText(LanguageManager.t("users_pass_new_hdr") + " " + username);
        ButtonType saveBtnType = new ButtonType(LanguageManager.t("users_pass_confirm_btn"), ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);
        PasswordField pf = new PasswordField();
        pf.setPromptText(LanguageManager.t("users_pass_new_prompt"));
        VBox content = new VBox(10, pf);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(dialogButton -> dialogButton == saveBtnType ? pf.getText() : null);
        var result = dialog.showAndWait();
        if (result.isPresent()) {
            String newPass = result.get();
            UserManager.setPassword(username, newPass);
            showInfoAlert(newPass.isEmpty()
                    ? LanguageManager.t("users_pass_removed_ok")
                    : LanguageManager.t("users_pass_updated_ok"));
        }
    }

    private boolean askAndVerifyPassword(String username, String headerText) {
        var dialog = new Dialog<String>();
        dialog.setTitle(LanguageManager.t("users_pass_dialog_title"));
        dialog.setHeaderText(headerText);
        ButtonType loginBtnType = new ButtonType(LanguageManager.t("users_pass_confirm_btn"), ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginBtnType, ButtonType.CANCEL);
        PasswordField pf = new PasswordField();
        pf.setPromptText(LanguageManager.t("login_pass_prompt"));
        VBox content = new VBox(10, pf);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(dialogButton -> dialogButton == loginBtnType ? pf.getText() : null);
        var result = dialog.showAndWait();
        if (result.isPresent()) {
            if (UserManager.checkPassword(username, result.get())) {
                return true;
            } else {
                showInfoAlert(LanguageManager.t("login_wrong_pass"));
            }
        }
        return false;
    }

    private void showInfoAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}