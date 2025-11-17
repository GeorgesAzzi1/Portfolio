package com.coffeeshop.views;

import com.coffeeshop.models.Role;
import com.coffeeshop.models.User;
import com.coffeeshop.utils.AppContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class DashboardView extends BaseView {
    private final AppContext context;

    public DashboardView(SceneManager sceneManager, AppContext context) {
        super(sceneManager);
        this.context = context;
        buildUi();
    }

    private void buildUi() {
        User user = context.getCurrentUser();
        if (user == null) {
            sceneManager.showLogin();
            return;
        }

        Text title = new Text("Dashboard");
        title.getStyleClass().add("view-title");

        Label welcome = new Label("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");

        VBox buttons = new VBox(12);
        buttons.setPadding(new Insets(32));
        buttons.setAlignment(Pos.CENTER_LEFT);

        Button salesButton = navButton("Sales & Billing", sceneManager::showSales);
        Button productButton = navButton("Product Management", sceneManager::showProductManagement);
        Button reportsButton = navButton("Reports", sceneManager::showReports);
        Button logoutButton = navButton("Logout", () -> {
            sceneManager.getAuthController().logout();
            sceneManager.showLogin();
        });

        buttons.getChildren().addAll(salesButton);
        if (user.getRole() == Role.ADMIN) {
            buttons.getChildren().add(productButton);
            buttons.getChildren().add(reportsButton);
        } else {
            productButton.setDisable(true);
            reportsButton.setDisable(true);
        }
        buttons.getChildren().add(logoutButton);

        setTop(new HBox(title));
        setCenter(buttons);
        setBottom(welcome);
    }
}
