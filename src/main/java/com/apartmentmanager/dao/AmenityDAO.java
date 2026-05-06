package com.apartmentmanager.dao;

import com.apartmentmanager.models.Amenity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AmenityDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    // Загружает удобства квартиры через связующую таблицу apartment_amenities (many-to-many)
    public List<Amenity> getByApartmentId(int apartmentId) {
        List<Amenity> amenities = new ArrayList<>();
        String sql = "SELECT a.* FROM amenities a " +
                     "JOIN apartment_amenities aa ON a.id = aa.amenity_id " +
                     "WHERE aa.apartment_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, apartmentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                amenities.add(new Amenity(
                        rs.getInt("id"),
                        rs.getString("name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return amenities;
    }
}
