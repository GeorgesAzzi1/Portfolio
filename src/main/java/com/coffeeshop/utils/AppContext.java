package com.coffeeshop.utils;

import com.coffeeshop.data.DataStore;
import com.coffeeshop.models.Product;
import com.coffeeshop.models.Sale;
import com.coffeeshop.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.ArrayList;
import java.util.List;

public class AppContext {
    private final DataStore dataStore;
    private final ObservableList<Product> products = FXCollections.observableArrayList();
    private final ObservableList<Sale> sales = FXCollections.observableArrayList();
    private final List<User> users = new ArrayList<>();
    private final ObjectProperty<User> currentUser = new SimpleObjectProperty<>();

    public AppContext(DataStore dataStore) {
        this.dataStore = dataStore;
        refreshAll();
    }

    public void refreshAll() {
        users.clear();
        users.addAll(dataStore.loadUsers());
        products.setAll(dataStore.loadProducts());
        sales.setAll(dataStore.loadSales());
    }

    public DataStore getDataStore() {
        return dataStore;
    }

    public List<User> getUsers() {
        return users;
    }

    public ObservableList<Product> getProducts() {
        return products;
    }

    public ObservableList<Sale> getSales() {
        return sales;
    }

    public ObjectProperty<User> currentUserProperty() {
        return currentUser;
    }

    public User getCurrentUser() {
        return currentUser.get();
    }

    public void setCurrentUser(User user) {
        currentUser.set(user);
    }

    public void persistProducts() {
        dataStore.saveProducts(products);
    }

    public void persistSales() {
        dataStore.saveSales(sales);
    }
}
