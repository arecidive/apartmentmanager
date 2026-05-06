package com.apartmentmanager.models;

// Класс, представляющий владельца квартиры
public class Owner {
    // Поля класса
    private int id;             // ID владельца в БД
    private String name;        // Имя владельца
    private final String phone;       // Телефон владельца
    private String email;       // Email владельца

    // Создает объект владельца с указанными данными (с ID)
    public Owner(int id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // Создает объект владельца с указанными данными (без ID)
    public Owner(String name, String phone, String email) {
        this(0, name, phone, email);
    }

    // Возвращает ID владельца
    public int getId() { return id; }
    // Устанавливает ID владельца
    public void setId(int id) { this.id = id; }
    
    // Возвращает имя владельца
    public String getName() { return name; }
    // Устанавливает имя владельца
    public void setName(String name) { this.name = name; }
    
    // Возвращает телефон владельца
    public String getPhone() { return phone; }

    // Возвращает email владельца
    public String getEmail() { return email; }
    // Устанавливает email владельца
    public void setEmail(String email) { this.email = email; }
}
