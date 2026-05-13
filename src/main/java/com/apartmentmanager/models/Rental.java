package com.apartmentmanager.models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

// Класс, представляющий аренду квартиры
public class Rental {
    // Константы для ограничений значений
    private static final int MAX_YEARS_FROM_TODAY = 1;  // Максимальный период от сегодняшнего дня

    // Поля класса
    private int id;                                   // ID аренды (бронирования) в БД
    private final Apartment apartment;                        // Арендованная квартира
    private final User user;                                  // Пользователь, который арендовал
    private final LocalDate startDate;                        // Дата начала аренды
    private final LocalDate endDate;                          // Дата окончания аренды
    private final int totalPrice;                             // Общая стоимость аренды
    private boolean isPaid;                                   // Статус оплаты

    // Создает объект аренды с указанным id (запись из БД)
    public Rental(int id, Apartment apartment, User user, LocalDate startDate, LocalDate endDate) {
        this(apartment, user, startDate, endDate);
        this.id = id;
    }

    // Создает объект новой аренды без id (до сохранения в БД)
    public Rental(Apartment apartment, User user, LocalDate startDate, LocalDate endDate) {
        if (apartment == null) {
            throw new IllegalArgumentException("Квартира не может быть null");
        }

        if (user == null) {
            throw new IllegalArgumentException("Пользователь не может быть null");
        }

        if (startDate == null) {
            throw new IllegalArgumentException("Дата начала аренды не может быть null");
        }

        if (endDate == null) {
            throw new IllegalArgumentException("Дата окончания аренды не может быть null");
        }

        // Порядок дат проверяем всегда; ограничения «не раньше сегодня» — только при новом бронировании
        // (см. validateNewBookingDates), иначе загрузка из БД ломается на прошлых арендах.
        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new IllegalArgumentException("Дата окончания должна быть позже даты начала");
        }

        this.apartment = apartment;
        this.user = user;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isPaid = false;

        // Вычисляет общую стоимость (цена за день * количество дней)
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        this.totalPrice = apartment.getPricePerDay() * (int)days;
    }

    // Возвращает ID аренды
    public int getId() { return id; }
    
    // Устанавливает ID аренды
    public void setId(int id) { this.id = id; }

    // Возвращает арендованную квартиру
    public Apartment getApartment() {
        return apartment;
    }

    // Возвращает пользователя, который арендовал квартиру
    public User getUser() {
        return user;
    }

    // Возвращает дату начала аренды
    public LocalDate getStartDate() {
        return startDate;
    }

    // Возвращает дату окончания аренды
    public LocalDate getEndDate() {
        return endDate;
    }

    // Возвращает общую стоимость аренды
    public int getTotalPrice() {
        return totalPrice;
    }

    // Проверяет, оплачена ли аренда
    public boolean isPaid() {
        return isPaid;
    }

    // Устанавливает статус оплаты аренды
    public void setPaid(boolean paid) {
        isPaid = paid;
    }

    // Возвращает количество дней аренды
    public long getDaysCount() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    // Проверяет, пересекается ли период аренды с указанными датами
    public boolean overlaps(LocalDate checkStartDate, LocalDate checkEndDate) {
        // Проверяет пересечение периодов
        return !(endDate.isBefore(checkStartDate) || startDate.isAfter(checkEndDate));
    }

    // Возвращает дату начала в виде строки в формате dd.MM.yyyy
    public String getFormattedStartDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return startDate.format(formatter);
    }

    // Возвращает дату окончания в виде строки в формате dd.MM.yyyy
    public String getFormattedEndDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return endDate.format(formatter);
    }

    // Возвращает период аренды в виде строки
    public String getFormattedPeriod() {
        return getFormattedStartDate() + " - " + getFormattedEndDate();
    }

    // Возвращает строковое представление аренды
    @Override
    public String toString() {
        return String.format("Аренда: %s - %s (%s, %d дней, %d руб.)",
                apartment.getAddress(), user.getName(), getFormattedPeriod(), getDaysCount(), totalPrice);
    }

    /** Проверка дат при создании брони из интерфейса (не при чтении из БД). */
    public static void validateNewBookingDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            throw new IllegalArgumentException("Дата начала аренды не может быть null");
        }
        if (endDate == null) {
            throw new IllegalArgumentException("Дата окончания аренды не может быть null");
        }
        assertDateWithinAllowedWindow(startDate);
        assertDateWithinAllowedWindow(endDate);
        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new IllegalArgumentException("Дата окончания должна быть позже даты начала");
        }
    }

    private static void assertDateWithinAllowedWindow(LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            throw new IllegalArgumentException("Дата не может быть раньше сегодняшнего дня");
        }
        LocalDate maxDate = today.plusYears(MAX_YEARS_FROM_TODAY);
        if (date.isAfter(maxDate)) {
            throw new IllegalArgumentException("Дата не может быть позже " + maxDate);
        }
    }
}
