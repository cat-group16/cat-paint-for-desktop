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
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.stream.Collectors;

public class UpdateChecker {

    public static final String CURRENT_VERSION = "1.1";

    private static final String GITHUB_USER = "cat-group16";
    private static final String GITHUB_REPO = "cat-paint-for-desktop";

    public static void checkForUpdates() {
        checkForUpdates(false);
    }

    public static void checkForUpdates(boolean manualCheck) {
        new Thread(() -> {
            try {
                String host = "raw." + "githubusercontent.com";
                URL versionUrl = new URI("https", host,
                        "/" + GITHUB_USER + "/" + GITHUB_REPO + "/master/version.txt", null).toURL();

                HttpURLConnection conn = (HttpURLConnection) versionUrl.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int code = conn.getResponseCode();
                if (code == 200) {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String latestVersion = reader.lines().collect(Collectors.joining("\n")).trim();

                        if (!latestVersion.isEmpty() && isNewerVersion(latestVersion, CURRENT_VERSION)) {
                            Platform.runLater(() -> showUpdateDialog(latestVersion));
                        } else if (manualCheck) {
                            Platform.runLater(() -> showInfo("Nessun aggiornamento",
                                    "Hai già l'ultima versione installata (v" + CURRENT_VERSION + ").\nVersione trovata su GitHub: " + latestVersion));
                        }
                    }
                } else if (manualCheck) {
                    Platform.runLater(() -> showInfo("Errore GitHub", "GitHub ha risposto con codice: " + code + "\nControlla che version.txt esista sul ramo master."));
                }
            } catch (Exception e) {
                if (manualCheck) {
                    Platform.runLater(() -> showInfo("Errore connessione", "Impossibile controllare gli aggiornamenti:\n" + e.getMessage()));
                }
            }
        }).start();
    }

    private static void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private static boolean isNewerVersion(String latest, String current) {
        String[] latestParts = latest.split("\\.");
        String[] currentParts = current.split("\\.");
        int length = Math.max(latestParts.length, currentParts.length);
        for (int i = 0; i < length; i++) {
            int l = i < latestParts.length ? Integer.parseInt(latestParts[i].replaceAll("[^0-9]", "")) : 0;
            int c = i < currentParts.length ? Integer.parseInt(currentParts[i].replaceAll("[^0-9]", "")) : 0;
            if (l > c) return true;
            if (l < c) return false;
        }
        return false;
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
                String path = "/" + GITHUB_USER + "/" + GITHUB_REPO + "/releases/download/v"
                        + newVersion + "/Cat-Paint-" + newVersion + ".exe";
                URL downloadUrl = new URI("https", "github.com", path, null).toURL();

                HttpURLConnection conn = (HttpURLConnection) downloadUrl.openConnection();
                conn.setInstanceFollowRedirects(true);

                int status = conn.getResponseCode();
                if (status == HttpURLConnection.HTTP_MOVED_TEMP
                        || status == HttpURLConnection.HTTP_MOVED_PERM
                        || status == HttpURLConnection.HTTP_SEE_OTHER
                        || status == 307 || status == 308) {
                    String newUrl = conn.getHeaderField("Location");
                    conn = (HttpURLConnection) new URI(newUrl).toURL().openConnection();
                }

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
