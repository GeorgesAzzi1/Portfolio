package com.coffeeshop.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public final class DataInitializer {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path USERS_FILE = DATA_DIR.resolve("users.txt");
    private static final Path PRODUCTS_FILE = DATA_DIR.resolve("products.txt");
    private static final Path SALES_FILE = DATA_DIR.resolve("sales.txt");

    private DataInitializer() {
    }

    public static void ensureDataFiles() {
        try {
            if (!Files.exists(DATA_DIR)) {
                Files.createDirectories(DATA_DIR);
            }
            if (!Files.exists(USERS_FILE)) {
                Files.write(USERS_FILE, List.of(
                        "admin|admin123|ADMIN",
                        "cashier|cashier123|CASHIER"
                ));
            }
            if (!Files.exists(PRODUCTS_FILE)) {
                Files.write(PRODUCTS_FILE, List.of(
                        "P-100|Espresso|Hot Drinks|3.50|40|BEVERAGE",
                        "P-101|Latte|Hot Drinks|4.25|35|BEVERAGE",
                        "P-102|Iced Americano|Cold Drinks|4.00|30|BEVERAGE",
                        "P-103|Caramel Frappé|Cold Drinks|5.25|25|BEVERAGE",
                        "P-200|Blueberry Muffin|Pastries|2.95|20|FOOD",
                        "P-201|Chocolate Croissant|Pastries|3.25|18|FOOD",
                        "P-202|Ham & Cheese Sandwich|Snacks|5.75|15|FOOD",
                        "P-203|Bagel with Cream Cheese|Snacks|3.10|22|FOOD"
                ));
            }
            if (!Files.exists(SALES_FILE)) {
                Files.createFile(SALES_FILE);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to initialize data directory", e);
        }
    }
}
