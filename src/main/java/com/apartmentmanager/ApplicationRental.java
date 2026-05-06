package com.apartmentmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// Главный класс приложения для управления квартирами
public class ApplicationRental extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        try {
            // Загружает главную страницу приложения
            FXMLLoader fxmlLoader = new FXMLLoader(ApplicationRental.class.getResource("main-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1200, 700);
            stage.setTitle("Посуточная аренда квартир в Санкт-Петербурге");
            stage.setResizable(false);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            // Логирует ошибку загрузки интерфейса и пробрасывает исключение дальше
            System.err.println("Ошибка при загрузке интерфейса: " + e.getMessage());
            throw e;
        }
    }
}
