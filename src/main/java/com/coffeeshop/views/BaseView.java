package com.coffeeshop.views;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

public abstract class BaseView extends BorderPane {
    protected final SceneManager sceneManager;

    protected BaseView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        setPadding(new Insets(16));
        getStyleClass().add("view-root");
    }

    protected void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Something went wrong");
        alert.setContentText(message);
        alert.showAndWait();
    }

    protected void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    protected Button navButton(String label, Runnable action) {
        Button button = new Button(label);
        button.getStyleClass().add("nav-button");
        button.setOnAction(e -> action.run());
        return button;
    }
}
