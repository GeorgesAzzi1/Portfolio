package com.coffeeshop.views;

import com.coffeeshop.controllers.ReportController;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.time.LocalDate;

public class ReportsView extends BaseView {
    private final ReportController reportController;

    public ReportsView(SceneManager sceneManager, ReportController reportController) {
        super(sceneManager);
        this.reportController = reportController;
        buildUi();
    }

    private void buildUi() {
        Text title = new Text("Reports");
        title.getStyleClass().add("view-title");
        Button backButton = navButton("Back to Dashboard", sceneManager::showDashboard);
        HBox header = new HBox(16, title, backButton);
        header.setAlignment(Pos.CENTER_LEFT);
        setTop(header);

        DatePicker datePicker = new DatePicker(LocalDate.now());
        Label dailySummaryLabel = new Label();
        Label weeklySummaryLabel = new Label();

        Runnable refresh = () -> {
            LocalDate selectedDate = datePicker.getValue();
            var daily = reportController.getDailySales(selectedDate);
            var weekly = reportController.getWeeklySales(selectedDate);
            dailySummaryLabel.setText(String.format(
                    "Daily (%s): sales $%.2f, tax $%.2f, discount $%.2f, orders %d",
                    selectedDate,
                    daily.totalSales(),
                    daily.totalTax(),
                    daily.totalDiscount(),
                    daily.transactions()));
            weeklySummaryLabel.setText(String.format(
                    "Weekly (ending %s): sales $%.2f, tax $%.2f, discount $%.2f, orders %d",
                    selectedDate,
                    weekly.totalSales(),
                    weekly.totalTax(),
                    weekly.totalDiscount(),
                    weekly.transactions()));
        };

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh.run());
        datePicker.valueProperty().addListener((obs, old, value) -> refresh.run());
        refresh.run();

        TableView<ReportController.InventoryStatus> inventoryTable = new TableView<>();
        inventoryTable.setItems(javafx.collections.FXCollections.observableArrayList(reportController.getInventoryStatuses()));
        inventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ReportController.InventoryStatus, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().product().getName()));
        TableColumn<ReportController.InventoryStatus, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().product().getCategory()));
        TableColumn<ReportController.InventoryStatus, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().product().getStockQuantity()));
        TableColumn<ReportController.InventoryStatus, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().lowStock() ? "LOW" : "OK"));

        inventoryTable.getColumns().addAll(nameCol, categoryCol, stockCol, statusCol);

        Button refreshInventoryButton = new Button("Reload Inventory");
        refreshInventoryButton.setOnAction(e ->
                inventoryTable.setItems(javafx.collections.FXCollections.observableArrayList(reportController.getInventoryStatuses())));

        VBox body = new VBox(12,
                new HBox(12, new Label("Select Date"), datePicker, refreshButton),
                dailySummaryLabel,
                weeklySummaryLabel,
                new Label("Inventory Status"),
                inventoryTable,
                refreshInventoryButton);
        body.setPadding(new Insets(16));
        VBox.setVgrow(inventoryTable, javafx.scene.layout.Priority.ALWAYS);

        setCenter(body);
    }
}
