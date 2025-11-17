package com.coffeeshop.data;

import com.coffeeshop.models.Product;
import com.coffeeshop.models.Sale;
import com.coffeeshop.models.User;

import java.util.List;

public interface DataStore {
    List<User> loadUsers();
    List<Product> loadProducts();
    List<Sale> loadSales();

    void saveProducts(List<Product> products);
    void saveSales(List<Sale> sales);
}
