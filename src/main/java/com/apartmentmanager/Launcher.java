package com.apartmentmanager;

import javafx.application.Application;

// Класс-запускатель JavaFX приложения
public class Launcher {
    // Запускает JavaFX приложение через основной класс ApplicationRental
    public static void main(String[] args) {
        Application.launch(ApplicationRental.class, args);
    }
}
