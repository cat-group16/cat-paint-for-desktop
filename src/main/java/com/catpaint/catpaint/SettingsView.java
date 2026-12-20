package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.prefs.Preferences;

public class SettingsView extends VBox {

    public static final String KEY_DEV_MODE = "developer_mode";
    public static final String KEY_CAT_LAYOUT = "cat_layout_enabled";

    private final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
    private int devClickCount = 0;

    public SettingsView(MainApp app) {
        setSpacing(20);
        setPadding(new Insets(35, 60, 35, 60));
        setAlignment(Pos.TOP_LEFT);
        getStyleClass().add("menu-container");

        Button btnBack = new Button("⬅️  Torna al Menu");
        btnBack.getStyleClass().add("tool-btn");
        btnBack.setOnAction(e -> app.showMenuView());

        Label title = new Label("⚙️ Impostazioni");
        title.getStyleClass().add("app-title");

        VBox infoCard = new VBox(12);
        infoCard.getStyleClass().add("settings-card");
        infoCard.setMaxWidth(550);

        Label versionLabel = new Label("Cat Paint Studio • Versione " + UpdateChecker.CURRENT_VERSION + " Desktop");
        versionLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B; -fx-cursor: hand;");
        Label hintLabel = new Label("Clicca 7 volte sul titolo sopra per le opzioni sviluppatore");
        hintLabel.getStyleClass().add("app-subtitle");

        Button btnCheckUpdate = new Button("🔄  Controlla aggiornamenti ora");
        btnCheckUpdate.getStyleClass().add("tool-btn");
        btnCheckUpdate.setOnAction(e -> UpdateChecker.checkForUpdates(true));

        VBox devCard = new VBox(12);
        devCard.getStyleClass().add("settings-card");
        devCard.setMaxWidth(550);

        Label devTitle = new Label("🐱💻 Opzioni Sviluppatore");
        devTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2563EB;");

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
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Ora sei uno sviluppatore! 🐱💻");
                alert.setHeaderText(null);
                alert.showAndWait();
            }
        });

        infoCard.getChildren().addAll(versionLabel, hintLabel, btnCheckUpdate);
        getChildren().addAll(btnBack, title, infoCard, devCard);
    }
}
