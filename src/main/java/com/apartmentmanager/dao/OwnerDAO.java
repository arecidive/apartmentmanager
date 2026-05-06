package com.apartmentmanager.dao;

import com.apartmentmanager.models.Owner;

import java.sql.*;

public class OwnerDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    // Загружает владельца по идентификатору
    public Owner getById(int id) {
        String sql = "SELECT * FROM owners WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractOwner(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Сохраняет владельца в БД (insert для новой записи, update при id > 0)
    public Owner save(Owner owner) {
        if (owner.getId() > 0) {
            return update(owner);
        } else {
            return insert(owner);
        }
    }

    private Owner insert(Owner owner) {
        // Сохраняет нового владельца и записывает сгенерированный id в объект
        String sql = "INSERT INTO owners (name, phone, email) VALUES (?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, owner.getName());
            pstmt.setString(2, owner.getPhone());
            pstmt.setString(3, owner.getEmail());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                owner.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return owner;
    }

    private Owner update(Owner owner) {
        // Обновляет контактные данные владельца
        String sql = "UPDATE owners SET name = ?, phone = ?, email = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, owner.getName());
            pstmt.setString(2, owner.getPhone());
            pstmt.setString(3, owner.getEmail());
            pstmt.setInt(4, owner.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return owner;
    }

    // Собирает модель Owner из строки ResultSet
    private Owner extractOwner(ResultSet rs) throws SQLException {
        return new Owner(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("email")
        );
    }
}
