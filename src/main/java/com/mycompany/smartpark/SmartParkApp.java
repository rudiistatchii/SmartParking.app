package com.mycompany.smartpark;

import controller.ParkirController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.ParkirService;
import view.SmartParkView;

/**
 * Entry point aplikasi SmartPark dengan arsitektur MVC (Model-View-Controller).
 */
public class SmartParkApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Inisialisasi komponen MVC
        ParkirService model = new ParkirService();
        SmartParkView view = new SmartParkView();
        Scene scene = view.createScene();
        new ParkirController(model, view);

        // 2. Konfigurasi Stage dan tampilkan penuh (maximized)
        primaryStage.setTitle("SmartPark - Sistem Manajemen Parkir");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
        primaryStage.show();

        // Fokus awal diarahkan ke field Nomor Polisi Masuk
        Platform.runLater(() -> view.getFieldNopolMasuk().requestFocus());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
