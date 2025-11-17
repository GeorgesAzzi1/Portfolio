package com.coffeeshop.models;

public class BeverageProduct extends Product {

    public BeverageProduct(String id, String name, String category, double price, int stockQuantity) {
        super(id, name, category, price, stockQuantity);
    }

    @Override
    public double getTaxRate() {
        return 0.08;
    }

    @Override
    public ProductType getType() {
        return ProductType.BEVERAGE;
    }
}
