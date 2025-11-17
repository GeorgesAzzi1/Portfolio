package com.coffeeshop.views;

import com.coffeeshop.controllers.ProductController;
import com.coffeeshop.models.Product;
import com.coffeeshop.models.ProductType;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.Locale;

public class ProductManagementView extends BaseView {
    private final ProductController productController;

    public ProductManagementView(SceneManager sceneManager, ProductController productController) {
        super(sceneManager);
        this.productController = productController;
        buildUi();
    }

    private void buildUi() {
        Text title = new Text("Product Management");
        title.getStyleClass().add("view-title");
        Button backButton = navButton("Back to Dashboard", sceneManager::showDashboard);
        HBox header = new HBox(16, title, backButton);
        header.setAlignment(Pos.CENTER_LEFT);
        setTop(header);

        FilteredList<Product> filteredProducts = new FilteredList<>(productController.getProducts(), product -> true);
        TableView<Product> tableView = new TableView<>(filteredProducts);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Product, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getId()));

        TableColumn<Product, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));

        TableColumn<Product, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCategory()));

        TableColumn<Product, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrice()));
        priceCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : String.format("$%.2f", value));
            }
        });

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getStockQuantity()));

        TableColumn<Product, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getType().name()));

        tableView.getColumns().addAll(idCol, nameCol, categoryCol, priceCol, stockCol, typeCol);

        TextField searchField = new TextField();
        searchField.setPromptText("Search by name or category");
        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            String query = newValue == null ? "" : newValue.toLowerCase(Locale.US);
            filteredProducts.setPredicate(product ->
                    product.getName().toLowerCase(Locale.US).contains(query) ||
                            product.getCategory().toLowerCase(Locale.US).contains(query));
        });

        ComboBox<String> categoryField = new ComboBox<>(FXCollections.observableArrayList(
                "Hot Drinks", "Cold Drinks", "Pastries", "Snacks"
        ));
        categoryField.setEditable(true);

        ComboBox<ProductType> typeField = new ComboBox<>(FXCollections.observableArrayList(ProductType.values()));
        typeField.getSelectionModel().select(ProductType.BEVERAGE);

        TextField nameField = new TextField();
        TextField priceField = new TextField();
        TextField stockField = new TextField();

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(16));

        form.addRow(0, new Label("Name"), nameField);
        form.addRow(1, new Label("Category"), categoryField);
        form.addRow(2, new Label("Price"), priceField);
        form.addRow(3, new Label("Stock"), stockField);
        form.addRow(4, new Label("Type"), typeField);

        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        HBox actions = new HBox(12, addButton, updateButton, deleteButton);

        addButton.setOnAction(e -> {
            try {
                productController.createProduct(
                        nameField.getText(),
                        categoryField.getEditor().getText(),
                        parsePrice(priceField),
                        parseStock(stockField),
                        typeField.getValue()
                );
                clearForm(nameField, categoryField, priceField, stockField, typeField);
                showInfo("Product added successfully.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        updateButton.setOnAction(e -> {
            Product selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a product to update.");
                return;
            }
            try {
                productController.updateProduct(
                        selected,
                        nameField.getText(),
                        categoryField.getEditor().getText(),
                        parsePrice(priceField),
                        parseStock(stockField)
                );
                showInfo("Product updated.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            Product selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a product to delete.");
                return;
            }
            productController.deleteProduct(selected);
            showInfo("Product deleted.");
            clearForm(nameField, categoryField, priceField, stockField, typeField);
        });

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection == null) {
                return;
            }
            nameField.setText(newSelection.getName());
            categoryField.getSelectionModel().select(newSelection.getCategory());
            categoryField.getEditor().setText(newSelection.getCategory());
            priceField.setText(String.valueOf(newSelection.getPrice()));
            stockField.setText(String.valueOf(newSelection.getStockQuantity()));
            typeField.getSelectionModel().select(newSelection.getType());
        });

        VBox leftPane = new VBox(12, new Label("Catalog"), searchField, tableView);
        VBox.setVgrow(tableView, javafx.scene.layout.Priority.ALWAYS);

        VBox rightPane = new VBox(16, new Label("Product Details"), form, actions);
        rightPane.setPadding(new Insets(16));
        rightPane.setPrefWidth(320);

        HBox body = new HBox(16, leftPane, rightPane);
        setCenter(body);
    }

    private double parsePrice(TextField field) {
        try {
            return Double.parseDouble(field.getText());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid price.");
        }
    }

    private int parseStock(TextField field) {
        try {
            return Integer.parseInt(field.getText());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid stock quantity.");
        }
    }

    private void clearForm(TextField nameField,
                           ComboBox<String> categoryField,
                           TextField priceField,
                           TextField stockField,
                           ComboBox<ProductType> typeField) {
        nameField.clear();
        categoryField.getSelectionModel().clearSelection();
        categoryField.getEditor().clear();
        priceField.clear();
        stockField.clear();
        typeField.getSelectionModel().select(ProductType.BEVERAGE);
    }
}
