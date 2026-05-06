package com.apartmentmanager.dao;

import com.apartmentmanager.models.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    // Загружает все платежи указанного бронирования (booking_id)
    public List<Payment> getByBookingId(int bookingId) {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE booking_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                payments.add(extractPayment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }

    // Сохраняет платеж в БД (insert для новой записи, update при id > 0)
    public Payment save(Payment payment) {
        if (payment.getId() > 0) {
            return update(payment);
        } else {
            return insert(payment);
        }
    }

    private Payment insert(Payment payment) {
        // Создаем платеж и сохраняем его id обратно в объект
        String sql = "INSERT INTO payments (booking_id, amount, status) VALUES (?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, payment.getBookingId());
            pstmt.setInt(2, payment.getAmount());
            pstmt.setString(3, payment.getStatus());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                payment.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payment;
    }

    private Payment update(Payment payment) {
        // В проекте обновляем только статус платежа
        String sql = "UPDATE payments SET status = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, payment.getStatus());
            pstmt.setInt(2, payment.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payment;
    }

    // Собирает модель Payment из строки ResultSet
    private Payment extractPayment(ResultSet rs) throws SQLException {
        return new Payment(
                rs.getInt("id"),
                rs.getInt("booking_id"),
                rs.getInt("amount"),
                rs.getTimestamp("payment_date").toLocalDateTime(),
                rs.getString("status")
        );
    }
}
