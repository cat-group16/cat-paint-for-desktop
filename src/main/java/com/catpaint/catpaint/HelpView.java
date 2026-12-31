package com.catpaint.catpaint;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class HelpView extends VBox {

    public HelpView(MainApp app) {
        setSpacing(14);
        setPadding(new Insets(12));
        setAlignment(Pos.TOP_CENTER);

        Label title = new Label(LanguageManager.t("help_title"));
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        VBox sections = new VBox(10);
        sections.setPadding(new Insets(4));
        sections.getChildren().addAll(
                createSection(LanguageManager.t("help_sec_shortcuts_title"), LanguageManager.t("help_sec_shortcuts_body")),
                createSection(LanguageManager.t("help_sec_draw_title"), LanguageManager.t("help_sec_draw_body")),
                createSection(LanguageManager.t("help_sec_notes_title"), LanguageManager.t("help_sec_notes_body")),
                createSection(LanguageManager.t("help_sec_users_title"), LanguageManager.t("help_sec_users_body")),
                createSection(LanguageManager.t("help_sec_recovery_title"), LanguageManager.t("help_sec_recovery_body"))
        );

        ScrollPane scrollPane = new ScrollPane(sections);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        HBox bottomBar = new HBox(10);
        bottomBar.setAlignment(Pos.CENTER);

        Button btnTutorial = new Button("🐱 " + LanguageManager.t("help_open_tutorial"));
        btnTutorial.getStyleClass().add("btn-primary");
        btnTutorial.setOnAction(e -> app.showTutorialView());

        bottomBar.getChildren().add(btnTutorial);
        getChildren().addAll(title, scrollPane, bottomBar);
    }

    private VBox createSection(String headingText, String bodyText) {
        VBox box = new VBox(4);
        box.getStyleClass().add("help-section-card");

        Label heading = new Label(headingText);
        heading.getStyleClass().add("help-section-title");

        Label body = new Label(bodyText);
        body.setWrapText(true);
        body.getStyleClass().add("help-section-body");

        box.getChildren().addAll(heading, body);
        return box;
    }
}