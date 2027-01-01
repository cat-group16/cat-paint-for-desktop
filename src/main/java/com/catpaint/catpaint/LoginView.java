package com.catpaint.catpaint;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class LoginView extends DesktopWindowHost {

    private static final String DARK_INPUT_STYLE =
            "-fx-background-color: #0F172A;" +
                    "-fx-text-fill: #F8FAFC;" +
                    "-fx-prompt-text-fill: #94A3B8;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                    "-fx-border-radius: 10px;" +
                    "-fx-padding: 8px 12px;";

    private static final String PRIMARY_BTN_STYLE =
            "-fx-background-color: linear-gradient(to right, #F43F5E, #EC4899);" +
                    "-fx-text-fill: #FFFFFF;" +
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 11px 20px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-cursor: hand;";

    private static final String SECONDARY_BTN_STYLE =
            "-fx-background-color: #334155;" +
                    "-fx-text-fill: #F8FAFC;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 9px 16px;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-cursor: hand;";

    private static final String EXIT_BTN_STYLE =
            "-fx-background-color: rgba(239, 68, 68, 0.24);" +
                    "-fx-text-fill: #FCA5A5;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 10px 16px;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-border-color: rgba(239, 68, 68, 0.50);" +
                    "-fx-border-radius: 12px;" +
                    "-fx-cursor: hand;";

    private final MainApp app;
    private final ComboBox<String> userCombo;
    private final Label errorLabel;

    public LoginView(MainApp app) {
        this.app = app;

        VBox content = new VBox(14);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(18));
        content.setStyle("-fx-background-color: #1E293B;");

        Label logo = new Label("🔐");
        logo.setStyle("-fx-font-size: 44px; -fx-text-fill: #F8FAFC;");

        Label title = new Label("Cat Paint Studio");
        title.getStyleClass().add("app-title");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        title.setAlignment(Pos.CENTER);

        Label subtitle = new Label(LanguageManager.t("login_sub_protected"));
        subtitle.getStyleClass().add("app-subtitle");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #CBD5E1;");

        userCombo = new ComboBox<>();
        userCombo.getItems().addAll(UserManager.getUsers());
        String activeUser = UserManager.getActiveUser();
        if (!activeUser.isEmpty()) {
            userCombo.setValue(activeUser);
        } else if (!userCombo.getItems().isEmpty()) {
            userCombo.setValue(userCombo.getItems().get(0));
        }
        userCombo.setMaxWidth(320);
        styleDarkComboBox(userCombo);

        PasswordField passField = new PasswordField();
        passField.setPromptText(LanguageManager.t("login_pass_prompt"));
        passField.setMaxWidth(320);
        passField.setStyle(DARK_INPUT_STYLE);

        errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 13px; -fx-font-weight: bold;");

        Runnable updatePassVisibility = () -> {
            String selected = userCombo.getValue();
            boolean enabled = UserManager.isUserEnabled(selected);
            boolean protectedUser = UserManager.hasPassword(selected);

            passField.setVisible(enabled && protectedUser);
            passField.setManaged(enabled && protectedUser);
            passField.clear();
            errorLabel.setText("");

            if (!enabled) {
                subtitle.setText(LanguageManager.t("login_sub_disabled"));
            } else if (protectedUser) {
                subtitle.setText(LanguageManager.t("login_sub_protected"));
            } else {
                subtitle.setText(LanguageManager.t("login_sub_open"));
            }
        };

        userCombo.setOnAction(e -> updatePassVisibility.run());
        updatePassVisibility.run();

        Runnable tryLogin = () -> {
            String selectedUser = userCombo.getValue();
            if (selectedUser == null) return;

            if (!UserManager.isUserEnabled(selectedUser)) {
                errorLabel.setText(LanguageManager.t("login_user_disabled"));
                return;
            }

            if (UserManager.checkPassword(selectedUser, passField.getText())) {
                UserManager.setActiveUser(selectedUser);
                if (this.app != null) {
                    this.app.showMenuView();
                }
            } else {
                errorLabel.setText(LanguageManager.t("login_wrong_pass"));
                passField.clear();
                passField.requestFocus();
            }
        };

        passField.setOnAction(e -> tryLogin.run());

        Button btnLogin = new Button(LanguageManager.t("login_btn"));
        btnLogin.setPrefWidth(320);
        btnLogin.getStyleClass().add("btn-primary");
        btnLogin.setStyle(PRIMARY_BTN_STYLE);
        btnLogin.setOnAction(e -> tryLogin.run());

        Button btnRecovery = new Button(LanguageManager.t("login_forgot_btn"));
        btnRecovery.setStyle("-fx-background-color: transparent; -fx-text-fill: #38BDF8; -fx-cursor: hand; -fx-font-size: 12px; -fx-underline: true;");
        btnRecovery.setOnAction(e -> openRecoveryDialog(LanguageManager.t("rec_reason_login")));

        Button btnExit = new Button(LanguageManager.t("menu_exit"));
        btnExit.setPrefWidth(320);
        btnExit.getStyleClass().add("btn-exit");
        btnExit.setStyle(EXIT_BTN_STYLE);
        btnExit.setOnAction(e -> {
            Platform.exit();
            System.exit(0);
        });

        HBox bottomLinks = new HBox(btnRecovery);
        bottomLinks.setAlignment(Pos.CENTER);

        content.getChildren().addAll(logo, title, subtitle, userCombo, passField, errorLabel, btnLogin, bottomLinks, btnExit);

        openWindow(
                "🔐 Login - Cat Paint Studio",
                content,
                460,
                520,
                () -> {
                    Platform.exit();
                    System.exit(0);
                }
        );

        Platform.runLater(() -> {
            if (passField.isVisible()) {
                passField.requestFocus();
            }
        });
    }

    public void openRecoveryDialog(String reason) {
        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (app != null && app.getPrimaryStage() != null) {
            dialog.initOwner(app.getPrimaryStage());
        }

        VBox box = new VBox(12);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle(
                "-fx-background-color: #1E293B;" +
                        "-fx-background-radius: 14px;" +
                        "-fx-border-color: #38BDF8;" +
                        "-fx-border-width: 1.5px;" +
                        "-fx-border-radius: 14px;"
        );

        Label recTitle = new Label("🔑 Recupero Password");
        recTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        Label recReason = new Label(reason != null && !reason.isBlank() ? reason : "Reimposta la password dell'account");
        recReason.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        recReason.setWrapText(true);

        ComboBox<String> targetUser = new ComboBox<>();
        targetUser.getItems().addAll(UserManager.getUsers());
        if (userCombo.getValue() != null) {
            targetUser.setValue(userCombo.getValue());
        } else if (!targetUser.getItems().isEmpty()) {
            targetUser.setValue(targetUser.getItems().get(0));
        }
        targetUser.setMaxWidth(Double.MAX_VALUE);
        styleDarkComboBox(targetUser);

        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("Nuova password");
        newPassField.setStyle(DARK_INPUT_STYLE);

        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Conferma nuova password");
        confirmPassField.setStyle(DARK_INPUT_STYLE);

        Label feedbackLabel = new Label("");
        feedbackLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        Button btnSave = new Button("Salva nuova password");
        btnSave.setStyle(PRIMARY_BTN_STYLE);
        btnSave.setOnAction(e -> {
            String selected = targetUser.getValue();
            String p1 = newPassField.getText();
            String p2 = confirmPassField.getText();

            if (selected == null || selected.isBlank()) {
                feedbackLabel.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 12px; -fx-font-weight: bold;");
                feedbackLabel.setText("Seleziona un utente.");
                return;
            }
            if (p1 == null || p1.isEmpty()) {
                feedbackLabel.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 12px; -fx-font-weight: bold;");
                feedbackLabel.setText("Inserisci una nuova password.");
                return;
            }
            if (!p1.equals(p2)) {
                feedbackLabel.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 12px; -fx-font-weight: bold;");
                feedbackLabel.setText("Le due password non coincidono.");
                return;
            }

            try {
                UserManager.class.getMethod("setPassword", String.class, String.class).invoke(null, selected, p1);
                feedbackLabel.setStyle("-fx-text-fill: #38BDF8; -fx-font-size: 12px; -fx-font-weight: bold;");
                feedbackLabel.setText("Password aggiornata per " + selected + ".");
                userCombo.setValue(selected);
                errorLabel.setText("");
                dialog.close();
            } catch (NoSuchMethodException ex) {
                feedbackLabel.setStyle("-fx-text-fill: #FBBF24; -fx-font-size: 12px; -fx-font-weight: bold;");
                feedbackLabel.setText("Aggiungi setPassword(utente, nuovaPass) in UserManager.");
            } catch (Exception ex) {
                feedbackLabel.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 12px; -fx-font-weight: bold;");
                feedbackLabel.setText("Errore durante l'aggiornamento.");
            }
        });

        Button btnCancel = new Button("Annulla");
        btnCancel.setStyle(SECONDARY_BTN_STYLE);
        btnCancel.setOnAction(e -> dialog.close());

        HBox actions = new HBox(10, btnSave, btnCancel);
        actions.setAlignment(Pos.CENTER_RIGHT);

        box.getChildren().addAll(recTitle, recReason, targetUser, newPassField, confirmPassField, feedbackLabel, actions);

        Scene scene = new Scene(box, 380, 320);
        scene.setFill(Color.TRANSPARENT);
        dialog.setScene(scene);
        dialog.centerOnScreen();
        dialog.showAndWait();
    }

    private <T> void styleDarkComboBox(ComboBox<T> combo) {
        combo.setStyle(
                "-fx-background-color: #0F172A;" +
                        "-fx-mark-color: #F8FAFC;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.14);" +
                        "-fx-border-radius: 10px;" +
                        "-fx-background-radius: 10px;"
        );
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
}