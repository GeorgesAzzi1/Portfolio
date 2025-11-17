package com.coffeeshop.models;

public class FoodProduct extends Product {

    public FoodProduct(String id, String name, String category, double price, int stockQuantity) {
        super(id, name, category, price, stockQuantity);
    }

    @Override
    public double getTaxRate() {
        return 0.05;
    }

    @Override
    public ProductType getType() {
        return ProductType.FOOD;
    }
}
