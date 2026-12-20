package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.stream.Collectors;

public class UpdateChecker {

    public static final String CURRENT_VERSION = "1.1";

    private static final String GITHUB_USER = "cat-group16";
    private static final String GITHUB_REPO = "cat-paint-for-desktop";

    private static final String VERSION_URL =
            "https://githubusercontent.com" + GITHUB_USER + "/" + GITHUB_REPO + "/master/version.txt";


    private static final String DOWNLOAD_URL_TEMPLATE =
            "https://github.com" + GITHUB_USER + "/" + GITHUB_REPO + "/releases/download/v%s/Cat-Paint-%s.exe";

    public static void checkForUpdates() {
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(VERSION_URL).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                if (conn.getResponseCode() == 200) {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String latestVersion = reader.lines().collect(Collectors.joining("\n")).trim();
                        if (!latestVersion.isEmpty() && !latestVersion.equals(CURRENT_VERSION)
                                && isNewerVersion(latestVersion, CURRENT_VERSION)) {
                            Platform.runLater(() -> showUpdateDialog(latestVersion));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }).start();
    }

    private static boolean isNewerVersion(String latest, String current) {
        return latest.compareTo(current) > 0;
    }

    private static void showUpdateDialog(String newVersion) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Aggiornamento disponibile 🐾");
        alert.setHeaderText("È disponibile Cat Paint v" + newVersion + "!");
        alert.setContentText("Versione attuale: " + CURRENT_VERSION + "\nVuoi scaricare e avviare subito l'aggiornamento?");

        alert.showAndWait().ifPresent(button -> {
            if (button == ButtonType.OK) {
                downloadAndInstall(newVersion);
            }
        });
    }

    private static void downloadAndInstall(String newVersion) {
        new Thread(() -> {
            try {
                String downloadUrl = String.format(DOWNLOAD_URL_TEMPLATE, newVersion, newVersion);
                HttpURLConnection conn = (HttpURLConnection) new URL(downloadUrl).openConnection();
                conn.setInstanceFollowRedirects(true);

                try (InputStream in = conn.getInputStream()) {
                    File tempInstaller = new File(System.getProperty("java.io.tmpdir"), "Cat-Paint-" + newVersion + ".exe");
                    Files.copy(in, tempInstaller.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    Desktop.getDesktop().open(tempInstaller);
                    Platform.exit();
                    System.exit(0);
                }
            } catch (Exception e) {
                Platform.runLater(() -> {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setTitle("Errore aggiornamento");
                    err.setContentText("Impossibile scaricare l'aggiornamento: " + e.getMessage());
                    err.showAndWait();
                });
            }
        }).start();
    }
}
