package com.apartmentmanager.models;

import java.time.LocalDateTime;

// Класс, представляющий оплату бронирования
public class Payment {
    // Поля класса
    private int id;                         // ID оплаты в БД
    private final int bookingId;                  // ID бронирования, к которому относится оплата
    private final int amount;                     // Сумма оплаты
    private final LocalDateTime paymentDate;      // Дата и время оплаты
    private String status;                  // Статус оплаты (например, PENDING/COMPLETED)

    // Создает объект оплаты с указанными данными (с ID)
    public Payment(int id, int bookingId, int amount, LocalDateTime paymentDate, String status) {
        this.id = id;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    // Создает объект оплаты без ID, с текущим временем платежа
    public Payment(int bookingId, int amount, String status) {
        this(0, bookingId, amount, LocalDateTime.now(), status);
    }

    // Возвращает ID оплаты
    public int getId() { return id; }
    // Устанавливает ID оплаты
    public void setId(int id) { this.id = id; }

    // Возвращает ID бронирования
    public int getBookingId() { return bookingId; }

    // Возвращает сумму оплаты
    public int getAmount() { return amount; }

    // Возвращает дату и время оплаты
    public LocalDateTime getPaymentDate() { return paymentDate; }

    // Возвращает статус оплаты
    public String getStatus() { return status; }
    // Устанавливает статус оплаты
    public void setStatus(String status) { this.status = status; }
}
