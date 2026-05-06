package com.apartmentmanager.models;

// Класс, представляющий удобство квартиры
public class Amenity {
    // Поля класса
    private int id;                 // ID удобства в БД
    private String name;            // Название удобства

    // Создает объект удобства с указанными данными (с ID)
    public Amenity(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Возвращает ID удобства
    public int getId() { return id; }
    // Устанавливает ID удобства
    public void setId(int id) { this.id = id; }

    // Возвращает название удобства
    public String getName() { return name; }
    // Устанавливает название удобства
    public void setName(String name) { this.name = name; }

    // Возвращает строковое представление удобства
    @Override
    public String toString() {
        return name;
    }
}
