package com.coffeeshop.controllers;

import com.coffeeshop.models.Product;
import com.coffeeshop.models.Sale;
import com.coffeeshop.utils.AppContext;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ReportController {
    private final AppContext context;

    public ReportController(AppContext context) {
        this.context = context;
    }

    public SalesSummary getDailySales(LocalDate date) {
        return summarize(context.getSales().stream()
                .filter(sale -> sale.getTimestamp().toLocalDate().isEqual(date))
                .collect(Collectors.toList()));
    }

    public SalesSummary getWeeklySales(LocalDate reference) {
        LocalDate start = reference.minusDays(6);
        return summarize(context.getSales().stream()
                .filter(sale -> {
                    LocalDate saleDate = sale.getTimestamp().toLocalDate();
                    return !saleDate.isBefore(start) && !saleDate.isAfter(reference);
                })
                .collect(Collectors.toList()));
    }

    public List<InventoryStatus> getInventoryStatuses() {
        return context.getProducts().stream()
                .map(product -> new InventoryStatus(product, product.getStockQuantity() < 10))
                .collect(Collectors.toList());
    }

    private SalesSummary summarize(List<Sale> sales) {
        double total = sales.stream().mapToDouble(Sale::getTotal).sum();
        double tax = sales.stream().mapToDouble(Sale::getTax).sum();
        double discount = sales.stream().mapToDouble(Sale::getDiscount).sum();
        return new SalesSummary(total, tax, discount, sales.size());
    }

    public record SalesSummary(double totalSales, double totalTax, double totalDiscount, int transactions) {
    }

    public record InventoryStatus(Product product, boolean lowStock) {
    }
}
