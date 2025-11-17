package com.coffeeshop.models;

import java.time.LocalDateTime;
import java.util.List;

public class Sale {
    private final String id;
    private final LocalDateTime timestamp;
    private final List<SaleItem> items;
    private final double subtotal;
    private final double tax;
    private final double discount;
    private final double total;

    public Sale(String id,
                LocalDateTime timestamp,
                List<SaleItem> items,
                double subtotal,
                double tax,
                double discount,
                double total) {
        this.id = id;
        this.timestamp = timestamp;
        this.items = items;
        this.subtotal = subtotal;
        this.tax = tax;
        this.discount = discount;
        this.total = total;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTax() {
        return tax;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTotal() {
        return total;
    }
}
