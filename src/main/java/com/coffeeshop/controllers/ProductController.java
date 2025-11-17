package com.coffeeshop.controllers;

import com.coffeeshop.models.*;
import com.coffeeshop.utils.AppContext;
import com.coffeeshop.utils.ValidationUtils;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProductController {
    private final AppContext context;

    public ProductController(AppContext context) {
        this.context = context;
    }

    public ObservableList<Product> getProducts() {
        return context.getProducts();
    }

    public Product createProduct(String name,
                                 String category,
                                 double price,
                                 int stock,
                                 ProductType type) {
        ValidationUtils.requireNonBlank(name, "Name");
        ValidationUtils.requireNonBlank(category, "Category");
        ValidationUtils.requirePositive(price, "Price");
        ValidationUtils.requireNonNegative(stock, "Stock");
        String id = generateId(type);
        Product product = instantiateProduct(type, id, name, category, price, stock);
        context.getProducts().add(product);
        context.persistProducts();
        return product;
    }

    public void updateProduct(Product product,
                              String newName,
                              String newCategory,
                              double newPrice,
                              int newStock) {
        ValidationUtils.requireNonBlank(newName, "Name");
        ValidationUtils.requireNonBlank(newCategory, "Category");
        ValidationUtils.requirePositive(newPrice, "Price");
        ValidationUtils.requireNonNegative(newStock, "Stock");
        product.setName(newName);
        product.setCategory(newCategory);
        product.setPrice(newPrice);
        product.setStockQuantity(newStock);
        context.persistProducts();
    }

    public void deleteProduct(Product product) {
        context.getProducts().remove(product);
        context.persistProducts();
    }

    public List<Product> search(String keyword, String categoryFilter) {
        String normalizedKeyword = keyword == null ? "" : keyword.toLowerCase(Locale.US);
        String normalizedCategory = categoryFilter == null ? "" : categoryFilter.toLowerCase(Locale.US);
        return context.getProducts().stream()
                .filter(product -> product.getName().toLowerCase(Locale.US).contains(normalizedKeyword)
                        || product.getCategory().toLowerCase(Locale.US).contains(normalizedKeyword))
                .filter(product -> normalizedCategory.isBlank()
                        || product.getCategory().toLowerCase(Locale.US).contains(normalizedCategory))
                .collect(Collectors.toList());
    }

    private String generateId(ProductType type) {
        String prefix = type == ProductType.BEVERAGE ? "B" : "F";
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.US);
    }

    private Product instantiateProduct(ProductType type,
                                       String id,
                                       String name,
                                       String category,
                                       double price,
                                       int stock) {
        return switch (type) {
            case BEVERAGE -> new BeverageProduct(id, name, category, price, stock);
            case FOOD -> new FoodProduct(id, name, category, price, stock);
        };
    }
}
