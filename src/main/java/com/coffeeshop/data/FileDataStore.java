package com.coffeeshop.data;

import com.coffeeshop.models.*;
import com.coffeeshop.utils.DateUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class FileDataStore implements DataStore {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path USERS_FILE = DATA_DIR.resolve("users.txt");
    private static final Path PRODUCTS_FILE = DATA_DIR.resolve("products.txt");
    private static final Path SALES_FILE = DATA_DIR.resolve("sales.txt");

    public FileDataStore() {
        DataInitializer.ensureDataFiles();
    }

    @Override
    public List<User> loadUsers() {
        try {
            ensureFile(USERS_FILE);
            return Files.readAllLines(USERS_FILE).stream()
                    .filter(line -> !line.isBlank())
                    .map(this::parseUser)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Unable to read users file", e);
        }
    }

    @Override
    public List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();
        try {
            ensureFile(PRODUCTS_FILE);
            for (String line : Files.readAllLines(PRODUCTS_FILE)) {
                if (line.isBlank()) {
                    continue;
                }
                products.add(parseProduct(line));
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to read products file", e);
        }
        return products;
    }

    @Override
    public List<Sale> loadSales() {
        List<Sale> sales = new ArrayList<>();
        try {
            ensureFile(SALES_FILE);
            for (String line : Files.readAllLines(SALES_FILE)) {
                if (line.isBlank()) {
                    continue;
                }
                sales.add(parseSale(line));
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to read sales file", e);
        }
        return sales;
    }

    @Override
    public void saveProducts(List<Product> products) {
        List<String> lines = products.stream()
                .map(this::serializeProduct)
                .collect(Collectors.toList());
        try {
            Files.write(PRODUCTS_FILE, lines);
        } catch (IOException e) {
            throw new RuntimeException("Unable to save products", e);
        }
    }

    @Override
    public void saveSales(List<Sale> sales) {
        List<String> lines = sales.stream()
                .map(this::serializeSale)
                .collect(Collectors.toList());
        try {
            Files.write(SALES_FILE, lines);
        } catch (IOException e) {
            throw new RuntimeException("Unable to save sales", e);
        }
    }

    private User parseUser(String line) {
        String[] parts = line.split("\\|");
        return new User(parts[0], parts[1], Role.valueOf(parts[2]));
    }

    private Product parseProduct(String line) {
        String[] parts = line.split("\\|");
        String id = parts[0];
        String name = parts[1];
        String category = parts[2];
        double price = Double.parseDouble(parts[3]);
        int stock = Integer.parseInt(parts[4]);
        ProductType type = ProductType.valueOf(parts[5]);
        return switch (type) {
            case BEVERAGE -> new BeverageProduct(id, name, category, price, stock);
            case FOOD -> new FoodProduct(id, name, category, price, stock);
        };
    }

    private String serializeProduct(Product product) {
        return String.join("|",
                product.getId(),
                product.getName(),
                product.getCategory(),
                Double.toString(product.getPrice()),
                Integer.toString(product.getStockQuantity()),
                product.getType().name()
        );
    }

    private Sale parseSale(String line) {
        String[] parts = line.split("\\|");
        String saleId = parts[0];
        LocalDateTime timestamp = DateUtils.parseTimestamp(parts[1]);
        List<SaleItem> items = Arrays.stream(parts[2].split(";"))
                .map(this::parseSaleItem)
                .collect(Collectors.toList());
        double subtotal = Double.parseDouble(parts[3]);
        double tax = Double.parseDouble(parts[4]);
        double discount = Double.parseDouble(parts[5]);
        double total = Double.parseDouble(parts[6]);
        return new Sale(saleId, timestamp, items, subtotal, tax, discount, total);
    }

    private SaleItem parseSaleItem(String itemString) {
        String[] parts = itemString.split("@");
        return new SaleItem(parts[0], parts[1], Integer.parseInt(parts[2]), Double.parseDouble(parts[3]));
    }

    private String serializeSale(Sale sale) {
        String items = sale.getItems().stream()
                .map(item -> String.join("@",
                        item.productId(),
                        item.productName(),
                        Integer.toString(item.quantity()),
                        Double.toString(item.unitPrice())))
                .collect(Collectors.joining(";"));
        return String.join("|",
                sale.getId(),
                DateUtils.formatTimestamp(sale.getTimestamp()),
                items,
                Double.toString(sale.getSubtotal()),
                Double.toString(sale.getTax()),
                Double.toString(sale.getDiscount()),
                Double.toString(sale.getTotal()));
    }

    private void ensureFile(Path file) throws IOException {
        if (!Files.exists(DATA_DIR)) {
            Files.createDirectories(DATA_DIR);
        }
        if (!Files.exists(file)) {
            Files.createFile(file);
        }
    }
}
