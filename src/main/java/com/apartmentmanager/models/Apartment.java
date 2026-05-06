package com.apartmentmanager.models;

import java.util.ArrayList;
import java.util.List;

// Класс, представляющий квартиру
public class Apartment {
    // Поля класса
    private int id;                         // ID квартиры в БД
    private final String address;           // Адрес квартиры
    private final String plan;              // Путь к изображению планировки
    private final int pricePerDay;          // Цена за день аренды
    private final double area;              // Площадь квартиры в квадратных метрах
    private final int rooms;                // Количество комнат
    private final int floor;                // Этаж
    private final String description;       // Описание квартиры
    private final Owner owner;              // Владелец квартиры
    private final List<Amenity> amenities;  // Список удобств

    // Создает объект квартиры с указанными параметрами (с ID)
    public Apartment(int id, String address, String plan, int pricePerDay, double area,
                     int rooms, int floor, String description, Owner owner, List<Amenity> amenities) {
        this.id = id;
        this.address = address;
        this.plan = plan;
        this.pricePerDay = pricePerDay;
        this.area = area;
        this.rooms = rooms;
        this.floor = floor;
        this.description = description;
        this.owner = owner;
        this.amenities = amenities != null ? amenities : new ArrayList<>();
    }

    // Для совместимости и новых квартир
    public Apartment(String address, String plan, int pricePerDay, double area,
                     int rooms, int floor, String description, Owner owner) {
        this(0, address, plan, pricePerDay, area, rooms, floor, description, owner, new ArrayList<>());
    }
    
    // Старый конструктор для совместимости с кодом, который передавал строки (опционально, если остался)
    public Apartment(String address, String plan, int pricePerDay, double area,
                     int rooms, int floor, String description, String ownerName,
                     String ownerPhone, String ownerEmail) {
        this(0, address, plan, pricePerDay, area, rooms, floor, description, new Owner(ownerName, ownerPhone, ownerEmail), new ArrayList<>());
    }

    // Возвращает ID квартиры
    public int getId() { return id; }

    // Устанавливает ID квартиры
    public void setId(int id) { this.id = id; }

    // Возвращает адрес квартиры
    public String getAddress() { return address; }

    // Возвращает путь к изображению планировки
    public String getPlan() { return plan; }

    // Возвращает цену за день аренды
    public int getPricePerDay() { return pricePerDay; }

    // Возвращает площадь квартиры
    public double getArea() { return area; }

    // Возвращает количество комнат
    public int getRooms() { return rooms; }

    // Возвращает этаж
    public int getFloor() { return floor; }

    // Возвращает текстовое описание квартиры
    public String getDescription() { return description; }

    // Возвращает владельца квартиры
    public Owner getOwner() { return owner; }

    // Возвращает список удобств
    public List<Amenity> getAmenities() { return amenities; }

    // Возвращает имя владельца (делегат для обратной совместимости)
    public String getOwnerName() { return owner != null ? owner.getName() : ""; }

    // Возвращает телефон владельца (делегат для обратной совместимости)
    public String getOwnerPhone() { return owner != null ? owner.getPhone() : ""; }

    // Возвращает email владельца (делегат для обратной совместимости)
    public String getOwnerEmail() { return owner != null ? owner.getEmail() : ""; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Apartment apartment = (Apartment) o;
        return id == apartment.id && (id != 0 || address.equals(apartment.address));
    }
}
