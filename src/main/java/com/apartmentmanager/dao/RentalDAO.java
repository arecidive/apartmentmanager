package com.apartmentmanager.dao;

import com.apartmentmanager.models.Apartment;
import com.apartmentmanager.models.Payment;
import com.apartmentmanager.models.Rental;
import com.apartmentmanager.models.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();
    private final ApartmentDAO apartmentDAO = new ApartmentDAO();
    private final UserDAO userDAO = new UserDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    // Загружает все бронирования из bookings
    public List<Rental> getAll() {
        List<Rental> rentals = new ArrayList<>();
        String sql = "SELECT * FROM bookings";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                rentals.add(extractRental(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rentals;
    }

    // Сохраняет бронирование в БД (insert для новой записи, update при id > 0; в приложении обычно insert)
    public Rental save(Rental rental) {
        if (rental.getId() > 0) {
            return update(rental);
        } else {
            return insert(rental);
        }
    }

    private Rental insert(Rental rental) {
        // Создаем запись бронирования и возвращаем объект с id из БД
        String sql = "INSERT INTO bookings (apartment_id, user_id, start_date, end_date, total_price) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, rental.getApartment().getId());
            pstmt.setInt(2, rental.getUser().getId());
            pstmt.setDate(3, Date.valueOf(rental.getStartDate()));
            pstmt.setDate(4, Date.valueOf(rental.getEndDate()));
            pstmt.setInt(5, rental.getTotalPrice());
            int affected = pstmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Не удалось сохранить бронирование: INSERT вернул 0 строк.");
            }

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                rental.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при сохранении бронирования в БД", e);
        }
        return rental;
    }

    private Rental update(Rental rental) {
        return rental;
    }

    // Удаляет бронирование по id (например, при отмене аренды в личном кабинете)
    public boolean delete(int id) {
        String sql = "DELETE FROM bookings WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Собирает модель Rental из строки БД и подгружает квартиру, пользователя и платежи
    private Rental extractRental(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int apartmentId = rs.getInt("apartment_id");
        int userId = rs.getInt("user_id");

        Apartment apartment = apartmentDAO.getById(apartmentId);
        User user = userDAO.getById(userId);

        Rental rental = new Rental(
                id,
                apartment,
                user,
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate()
        );

        List<Payment> payments = paymentDAO.getByBookingId(id);
        boolean isPaid = payments.stream().anyMatch(p -> "COMPLETED".equalsIgnoreCase(p.getStatus()));
        rental.setPaid(isPaid);

        return rental;
    }
}
