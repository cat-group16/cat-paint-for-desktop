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

    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
    private int devClickCount = 0;

    public SettingsView(MainApp app) {
        setSpacing(20);
        setPadding(new Insets(35, 60, 35, 60));
        setAlignment(Pos.TOP_LEFT);
        getStyleClass().add("menu-container");

        Button btnBack = new Button(LanguageManager.t("back_menu"));
        btnBack.getStyleClass().add("tool-btn");
        btnBack.setOnAction(e -> app.showMenuView());

        Label title = new Label(LanguageManager.t("settings_title"));
        title.getStyleClass().add("app-title");

        VBox infoCard = new VBox(14);
        infoCard.getStyleClass().add("settings-card");
        infoCard.setMaxWidth(550);

        Label versionLabel = new Label("Cat Paint Studio • Versione " + UpdateChecker.CURRENT_VERSION + " Desktop");
        versionLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC; -fx-cursor: hand;");
        Label hintLabel = new Label("Clicca 7 volte sul titolo sopra per le opzioni sviluppatore");
        hintLabel.getStyleClass().add("app-subtitle");

        Label langLabel = new Label(LanguageManager.t("lang_label"));
        langLabel.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 14px; -fx-font-weight: bold;");

        ComboBox<String> langCombo = new ComboBox<>();
        langCombo.getItems().addAll("English", "Italiano", "Español", "Français");
        String current = LanguageManager.getLanguage();
        if ("it".equals(current)) langCombo.setValue("Italiano");
        else if ("es".equals(current)) langCombo.setValue("Español");
        else if ("fr".equals(current)) langCombo.setValue("Français");
        else langCombo.setValue("English");

        langCombo.setOnAction(e -> {
            String val = langCombo.getValue();
            if ("Italiano".equals(val)) LanguageManager.setLanguage("it");
            else if ("Español".equals(val)) LanguageManager.setLanguage("es");
            else if ("Français".equals(val)) LanguageManager.setLanguage("fr");
            else LanguageManager.setLanguage("en");
            app.showSettingsView();
        });

        HBox langBox = new HBox(12, langLabel, langCombo);
        langBox.setAlignment(Pos.CENTER_LEFT);

        CheckBox switchXmas = new CheckBox("Decorazioni di Natale (Neve, Luci e Timbri) 🎄🎁");
        switchXmas.setSelected(prefs.getBoolean(KEY_XMAS_MODE, true));
        switchXmas.setOnAction(e -> prefs.putBoolean(KEY_XMAS_MODE, switchXmas.isSelected()));

        Button btnCheckUpdate = new Button(LanguageManager.t("check_update"));
        btnCheckUpdate.getStyleClass().add("tool-btn");
        btnCheckUpdate.setOnAction(e -> UpdateChecker.checkForUpdates(true));

        Button btnReset = new Button(LanguageManager.t("reset_btn"));
        btnReset.getStyleClass().add("btn-exit-small");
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

        VBox devCard = new VBox(12);
        devCard.getStyleClass().add("settings-card");
        devCard.setMaxWidth(550);

        Label devTitle = new Label("🐱 Opzioni Sviluppatore");
        devTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #38BDF8;");

        CheckBox switchCatLayout = new CheckBox("Mostra decorazioni gatto nella barra di stato 🐾");
        switchCatLayout.setSelected(prefs.getBoolean(KEY_CAT_LAYOUT, true));
        switchCatLayout.setOnAction(e -> prefs.putBoolean(KEY_CAT_LAYOUT, switchCatLayout.isSelected()));

        Button btnDisableDev = new Button("Disattiva modalità sviluppatore");
        btnDisableDev.getStyleClass().add("tool-btn");
        btnDisableDev.setOnAction(e -> {
            prefs.putBoolean(KEY_DEV_MODE, false);
            devClickCount = 0;
            devCard.setVisible(false);
            devCard.setManaged(false);
        });

        devCard.getChildren().addAll(devTitle, switchCatLayout, btnDisableDev);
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
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Ora sei uno sviluppatore! 🐱");
                alert.setHeaderText(null);
                alert.showAndWait();
            }
        });

        infoCard.getChildren().addAll(versionLabel, hintLabel, langBox, switchXmas, actionButtons);
        getChildren().addAll(btnBack, title, infoCard, devCard);
    }
}
