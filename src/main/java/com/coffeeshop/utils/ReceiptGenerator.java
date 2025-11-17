package com.coffeeshop.utils;

import com.coffeeshop.models.Sale;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
public final class ReceiptGenerator {
    private static final Path RECEIPT_DIR = Paths.get("receipts");
    private static final DateTimeFormatter FILE_NAME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private ReceiptGenerator() {
    }

    public static Path generateReceipt(Sale sale) {
        try {
            if (!Files.exists(RECEIPT_DIR)) {
                Files.createDirectories(RECEIPT_DIR);
            }
            String content = buildReceiptContent(sale);
            String safeId = sale.getId().replaceAll("[^A-Za-z0-9]", "");
            Path path = RECEIPT_DIR.resolve("receipt-" + FILE_NAME_FORMAT.format(sale.getTimestamp()) + "-" + safeId + ".txt");
            Files.writeString(path, content);
            return path;
        } catch (IOException e) {
            throw new RuntimeException("Unable to write receipt file", e);
        }
    }

    private static String buildReceiptContent(Sale sale) {
        StringBuilder builder = new StringBuilder();
        builder.append("Coffee Shop POS Receipt").append(System.lineSeparator());
        builder.append("Sale ID: ").append(sale.getId()).append(System.lineSeparator());
        builder.append("Time: ").append(sale.getTimestamp()).append(System.lineSeparator());
        builder.append("-----------------------------------").append(System.lineSeparator());
        sale.getItems().forEach(item -> builder.append(item.productName())
                .append(" x ")
                .append(item.quantity())
                .append(" @ ")
                .append(String.format("%.2f", item.unitPrice()))
                .append(" = ")
                .append(String.format("%.2f", item.lineTotal()))
                .append(System.lineSeparator()));
        builder.append("-----------------------------------").append(System.lineSeparator());
        builder.append(String.format("Subtotal: $%.2f%n", sale.getSubtotal()));
        builder.append(String.format("Tax: $%.2f%n", sale.getTax()));
        builder.append(String.format("Discount: -$%.2f%n", sale.getDiscount()));
        builder.append(String.format("Total: $%.2f%n", sale.getTotal()));
        builder.append("Thank you for visiting!");
        return builder.toString();
    }
}
