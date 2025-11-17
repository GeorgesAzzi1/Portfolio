package com.coffeeshop;

import com.coffeeshop.data.DataStore;
import com.coffeeshop.data.FileDataStore;
import com.coffeeshop.utils.AppContext;
import com.coffeeshop.views.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class CoffeeShopPOSApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        DataStore dataStore = new FileDataStore();
        AppContext appContext = new AppContext(dataStore);
        SceneManager sceneManager = new SceneManager(primaryStage, appContext);
        sceneManager.showLogin();
        primaryStage.setTitle("Coffee Shop POS System");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
