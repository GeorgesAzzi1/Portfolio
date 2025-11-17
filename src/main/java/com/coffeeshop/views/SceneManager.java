package com.coffeeshop.views;

import com.coffeeshop.controllers.AuthController;
import com.coffeeshop.controllers.ProductController;
import com.coffeeshop.controllers.ReportController;
import com.coffeeshop.controllers.SalesController;
import com.coffeeshop.utils.AppContext;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {
    private final Stage stage;
    private final AppContext context;
    private final AuthController authController;
    private final ProductController productController;
    private final SalesController salesController;
    private final ReportController reportController;

    public SceneManager(Stage stage, AppContext context) {
        this.stage = stage;
        this.context = context;
        this.authController = new AuthController(context);
        this.productController = new ProductController(context);
        this.salesController = new SalesController(context);
        this.reportController = new ReportController(context);
    }

    public void showLogin() {
        LoginView view = new LoginView(this, authController, context);
        stage.setScene(wrap(view));
    }

    public void showDashboard() {
        DashboardView view = new DashboardView(this, context);
        stage.setScene(wrap(view));
    }

    public void showProductManagement() {
        ProductManagementView view = new ProductManagementView(this, productController);
        stage.setScene(wrap(view));
    }

    public void showSales() {
        SalesView view = new SalesView(this, productController, salesController);
        stage.setScene(wrap(view));
    }

    public void showReports() {
        ReportsView view = new ReportsView(this, reportController);
        stage.setScene(wrap(view));
    }

    public AppContext getContext() {
        return context;
    }

    public SalesController getSalesController() {
        return salesController;
    }

    public ProductController getProductController() {
        return productController;
    }

    public ReportController getReportController() {
        return reportController;
    }

    public AuthController getAuthController() {
        return authController;
    }

    private Scene wrap(BaseView view) {
        Scene scene = new Scene(view, 1100, 700);
        var stylesheet = BaseView.class.getResource("/style.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }
        return scene;
    }
}
