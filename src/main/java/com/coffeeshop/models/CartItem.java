package com.coffeeshop.models;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class CartItem {
    private final Product product;
    private final IntegerProperty quantity = new SimpleIntegerProperty(0);

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity.set(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public int getQuantity() {
        return quantity.get();
    }

    public void setQuantity(int value) {
        quantity.set(value);
    }

    public double getLineTotal() {
        return product.getPrice() * getQuantity();
    }

    public double getLineTax() {
        return product.calculateTax(getQuantity());
    }
}
