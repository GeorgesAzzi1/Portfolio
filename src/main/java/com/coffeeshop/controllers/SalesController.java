package com.coffeeshop.controllers;

import com.coffeeshop.models.CartItem;
import com.coffeeshop.models.Product;
import com.coffeeshop.models.Sale;
import com.coffeeshop.models.SaleItem;
import com.coffeeshop.utils.AppContext;
import com.coffeeshop.utils.ReceiptGenerator;
import com.coffeeshop.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class SalesController {
    private static final double DISCOUNT_THRESHOLD = 50.0;
    private static final double DISCOUNT_RATE = 0.1;

    private final AppContext context;
    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();

    public SalesController(AppContext context) {
        this.context = context;
    }

    public ObservableList<CartItem> getCartItems() {
        return cartItems;
    }

    public void addToCart(Product product, int quantity) {
        ValidationUtils.requirePositive(quantity, "Quantity");
        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for " + product.getName());
        }
        CartItem existing = cartItems.stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);
        if (existing == null) {
            cartItems.add(new CartItem(product, quantity));
        } else {
            int newQuantity = existing.getQuantity() + quantity;
            if (newQuantity > product.getStockQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for " + product.getName());
            }
            existing.setQuantity(newQuantity);
        }
    }

    public void updateQuantity(CartItem item, int quantity) {
        ValidationUtils.requireNonNull(item, "Cart item");
        ValidationUtils.requirePositive(quantity, "Quantity");
        if (quantity > item.getProduct().getStockQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for " + item.getProduct().getName());
        }
        item.setQuantity(quantity);
    }

    public void removeItem(CartItem item) {
        cartItems.remove(item);
    }

    public double calculateSubtotal() {
        return cartItems.stream().mapToDouble(CartItem::getLineTotal).sum();
    }

    public double calculateTax() {
        return cartItems.stream().mapToDouble(CartItem::getLineTax).sum();
    }

    public double calculateDiscount() {
        double subtotal = calculateSubtotal();
        return subtotal >= DISCOUNT_THRESHOLD ? subtotal * DISCOUNT_RATE : 0.0;
    }

    public double calculateTotal() {
        return calculateSubtotal() + calculateTax() - calculateDiscount();
    }

    public Sale checkout() {
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
        for (CartItem item : cartItems) {
            if (item.getQuantity() > item.getProduct().getStockQuantity()) {
                throw new IllegalStateException("Insufficient stock for " + item.getProduct().getName());
            }
        }
        double subtotal = calculateSubtotal();
        double tax = calculateTax();
        double discount = calculateDiscount();
        double total = calculateTotal();

        List<SaleItem> items = cartItems.stream()
                .map(item -> new SaleItem(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getProduct().getPrice()))
                .collect(Collectors.toList());

        Sale sale = new Sale(
                "S-" + UUID.randomUUID(),
                LocalDateTime.now(),
                items,
                subtotal,
                tax,
                discount,
                total
        );

        items.forEach(item -> {
            Product product = context.getProducts().stream()
                    .filter(p -> p.getId().equals(item.productId()))
                    .findFirst()
                    .orElseThrow();
            product.adjustStock(-item.quantity());
        });

        context.persistProducts();
        context.getSales().add(sale);
        context.persistSales();
        ReceiptGenerator.generateReceipt(sale);
        cartItems.clear();
        return sale;
    }

    public void clearCart() {
        cartItems.clear();
    }
}
