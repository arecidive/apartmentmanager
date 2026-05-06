package com.apartmentmanager.dao;

import com.apartmentmanager.models.Amenity;
import com.apartmentmanager.models.Apartment;
import com.apartmentmanager.models.Owner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApartmentDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();
    private final OwnerDAO ownerDAO = new OwnerDAO();
    private final AmenityDAO amenityDAO = new AmenityDAO();

    // Загружает квартиру по идентификатору
    public Apartment getById(int id) {
        String sql = "SELECT * FROM apartments WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractApartment(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Загружает все квартиры каталога (главная страница)
    public List<Apartment> getAll() {
        List<Apartment> apartments = new ArrayList<>();
        String sql = "SELECT * FROM apartments";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                apartments.add(extractApartment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return apartments;
    }

    // Собирает модель Apartment из строки БД и подгружает владельца и удобства
    private Apartment extractApartment(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int ownerId = rs.getInt("owner_id");
        
        Owner owner = ownerDAO.getById(ownerId);
        List<Amenity> amenities = amenityDAO.getByApartmentId(id);

        return new Apartment(
                id,
                rs.getString("address"),
                rs.getString("plan_image"),
                rs.getInt("price_per_day"),
                rs.getDouble("area"),
                rs.getInt("rooms"),
                rs.getInt("floor"),
                rs.getString("description"),
                owner,
                amenities
        );
    }
}
