package com.coffeeshop.models;

public record SaleItem(String productId, String productName, int quantity, double unitPrice) {
    public double lineTotal() {
        return unitPrice * quantity;
    }
}
