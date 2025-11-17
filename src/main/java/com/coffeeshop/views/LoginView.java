package com.coffeeshop.views;

import com.coffeeshop.controllers.AuthController;
import com.coffeeshop.models.User;
import com.coffeeshop.utils.AppContext;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

public class LoginView extends BaseView {
    private final AuthController authController;
    private final AppContext context;

    public LoginView(SceneManager sceneManager, AuthController authController, AppContext context) {
        super(sceneManager);
        this.authController = authController;
        this.context = context;
        buildUi();
    }

    private void buildUi() {
        GridPane form = new GridPane();
        form.setAlignment(Pos.CENTER);
        form.setHgap(12);
        form.setVgap(12);

        Text title = new Text("Coffee Shop POS Login");
        title.getStyleClass().add("view-title");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Login");
        loginButton.getStyleClass().add("primary-button");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            try {
                User user = authController.login(username, password)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
                context.setCurrentUser(user);
                sceneManager.showDashboard();
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        form.add(new Label("Username"), 0, 0);
        form.add(usernameField, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(passwordField, 1, 1);
        form.add(loginButton, 1, 2);

        setCenter(form);
        setTop(new HBox(title));
    }
}
