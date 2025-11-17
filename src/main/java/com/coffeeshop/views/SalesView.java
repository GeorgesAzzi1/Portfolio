package com.coffeeshop.views;

import com.coffeeshop.controllers.ProductController;
import com.coffeeshop.controllers.SalesController;
import com.coffeeshop.models.CartItem;
import com.coffeeshop.models.Product;
import com.coffeeshop.models.Sale;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.converter.IntegerStringConverter;

import java.util.Locale;

public class SalesView extends BaseView {
    private final ProductController productController;
    private final SalesController salesController;
    private Label subtotalLabel;
    private Label taxLabel;
    private Label discountLabel;
    private Label totalLabel;

    public SalesView(SceneManager sceneManager,
                     ProductController productController,
                     SalesController salesController) {
        super(sceneManager);
        this.productController = productController;
        this.salesController = salesController;
        buildUi();
    }

    private void buildUi() {
        Text title = new Text("Sales & Billing");
        title.getStyleClass().add("view-title");
        Button backButton = navButton("Back to Dashboard", sceneManager::showDashboard);
        HBox header = new HBox(16, title, backButton);
        header.setAlignment(Pos.CENTER_LEFT);
        setTop(header);

        FilteredList<Product> filteredProducts = new FilteredList<>(productController.getProducts(), product -> true);
        TableView<Product> productTable = new TableView<>(filteredProducts);
        productTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Product, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));
        TableColumn<Product, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCategory()));
        TableColumn<Product, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(String.format("$%.2f", data.getValue().getPrice())));
        TableColumn<Product, String> stockCol = new TableColumn<>("In Stock");
        stockCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(String.valueOf(data.getValue().getStockQuantity())));
        productTable.getColumns().addAll(nameCol, categoryCol, priceCol, stockCol);

        SimpleStringProperty searchTerm = new SimpleStringProperty("");
        SimpleStringProperty categoryTerm = new SimpleStringProperty("");

        TextField searchField = new TextField();
        searchField.setPromptText("Search products");
        searchField.textProperty().addListener((obs, old, value) -> {
            searchTerm.set(value == null ? "" : value.toLowerCase(Locale.US));
            applyFilter(filteredProducts, searchTerm.get(), categoryTerm.get());
        });

        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll("All", "Hot Drinks", "Cold Drinks", "Pastries", "Snacks");
        categoryFilter.getSelectionModel().selectFirst();
        categoryFilter.valueProperty().addListener((obs, old, value) -> {
            categoryTerm.set(value == null || value.equals("All") ? "" : value.toLowerCase(Locale.US));
            applyFilter(filteredProducts, searchTerm.get(), categoryTerm.get());
        });
        categoryTerm.set("");
        applyFilter(filteredProducts, searchTerm.get(), categoryTerm.get());

        Spinner<Integer> quantitySpinner = new Spinner<>(1, 50, 1);

        Button addToCartButton = new Button("Add to Cart");
        addToCartButton.setOnAction(e -> {
            Product selected = productTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a product first.");
                return;
            }
            try {
                salesController.addToCart(selected, quantitySpinner.getValue());
                refreshTotals();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        HBox productActions = new HBox(12, new Label("Qty"), quantitySpinner, addToCartButton);

        VBox productPane = new VBox(12,
                new Label("Catalog"),
                searchField,
                new HBox(8, new Label("Category"), categoryFilter),
                productTable,
                productActions);
        VBox.setVgrow(productTable, Priority.ALWAYS);
        productPane.setPadding(new Insets(16));

        TableView<CartItem> cartTable = new TableView<>(salesController.getCartItems());
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<CartItem, String> cartNameCol = new TableColumn<>("Item");
        cartNameCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getProduct().getName()));
        TableColumn<CartItem, String> cartPriceCol = new TableColumn<>("Price");
        cartPriceCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(String.format("$%.2f", data.getValue().getProduct().getPrice())));
        TableColumn<CartItem, Integer> cartQtyCol = new TableColumn<>("Qty");
        cartQtyCol.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        cartQtyCol.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        cartQtyCol.setOnEditCommit(event -> {
            CartItem item = event.getRowValue();
            try {
                salesController.updateQuantity(item, event.getNewValue());
                refreshTotals();
                cartTable.refresh();
            } catch (Exception ex) {
                showError(ex.getMessage());
                cartTable.refresh();
            }
        });
        TableColumn<CartItem, String> cartTotalCol = new TableColumn<>("Total");
        cartTotalCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(String.format("$%.2f", data.getValue().getLineTotal())));
        cartTable.getColumns().addAll(cartNameCol, cartPriceCol, cartQtyCol, cartTotalCol);
        cartTable.setEditable(true);

        Button removeButton = new Button("Remove");
        removeButton.setOnAction(e -> {
            CartItem selected = cartTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select an item to remove.");
                return;
            }
            salesController.removeItem(selected);
            refreshTotals();
        });

        Button clearButton = new Button("Clear Cart");
        clearButton.setOnAction(e -> {
            salesController.clearCart();
            refreshTotals();
        });

        subtotalLabel = new Label();
        taxLabel = new Label();
        discountLabel = new Label();
        totalLabel = new Label();
        refreshTotals();

        Button checkoutButton = new Button("Checkout");
        checkoutButton.getStyleClass().add("primary-button");
        checkoutButton.setOnAction(e -> {
            try {
                Sale sale = salesController.checkout();
                refreshTotals();
                showReceiptSummary(sale);
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        VBox cartPane = new VBox(12,
                new Label("Cart"),
                cartTable,
                new HBox(12, removeButton, clearButton),
                subtotalLabel,
                taxLabel,
                discountLabel,
                totalLabel,
                checkoutButton);
        VBox.setVgrow(cartTable, Priority.ALWAYS);
        cartPane.setPadding(new Insets(16));
        cartPane.setPrefWidth(400);

        HBox body = new HBox(16, productPane, cartPane);
        setCenter(body);
    }

    private void refreshTotals() {
        if (subtotalLabel == null) {
            return;
        }
        subtotalLabel.setText(String.format("Subtotal: $%.2f", salesController.calculateSubtotal()));
        taxLabel.setText(String.format("Tax: $%.2f", salesController.calculateTax()));
        discountLabel.setText(String.format("Discount: -$%.2f", salesController.calculateDiscount()));
        totalLabel.setText(String.format("Total: $%.2f", salesController.calculateTotal()));
    }

    private void showReceiptSummary(Sale sale) {
        StringBuilder message = new StringBuilder("Items:\n");
        sale.getItems().forEach(item -> message.append(item.productName())
                .append(" x")
                .append(item.quantity())
                .append(" = $")
                .append(String.format("%.2f", item.lineTotal()))
                .append("\n"));
        message.append(String.format("\nSubtotal: $%.2f\nTax: $%.2f\nDiscount: -$%.2f\nTotal: $%.2f",
                sale.getSubtotal(), sale.getTax(), sale.getDiscount(), sale.getTotal()));
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText("Receipt " + sale.getId());
        alert.setContentText(message.toString());
        alert.showAndWait();
    }

    private void applyFilter(FilteredList<Product> list, String search, String category) {
        list.setPredicate(product -> {
            boolean matchesSearch = search == null || search.isBlank()
                    || product.getName().toLowerCase(Locale.US).contains(search)
                    || product.getCategory().toLowerCase(Locale.US).contains(search);
            boolean matchesCategory = category == null || category.isBlank()
                    || product.getCategory().toLowerCase(Locale.US).contains(category);
            return matchesSearch && matchesCategory;
        });
    }
}
