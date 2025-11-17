package com.coffeeshop.models;

import java.util.Objects;

public abstract class Product {
    private final String id;
    private String name;
    private String category;
    private double price;
    private int stockQuantity;

    protected Product(String id, String name, String category, double price, int stockQuantity) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.category = Objects.requireNonNull(category);
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = Objects.requireNonNull(category);
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public void adjustStock(int delta) {
        int updated = this.stockQuantity + delta;
        if (updated < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        this.stockQuantity = updated;
    }

    public double calculateTax(double quantity) {
        return getTaxRate() * price * quantity;
    }

    public abstract double getTaxRate();

    public abstract ProductType getType();
}
