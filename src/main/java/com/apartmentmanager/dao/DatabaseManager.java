package com.apartmentmanager.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseManager {
    private static DatabaseManager instance;
    private final String url;
    private final String user;
    private final String password;

    // Читает параметры подключения из application.properties и выбирает нужную СУБД по db.type
    private DatabaseManager() {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new RuntimeException("application.properties not found");
            }
            props.load(in);
            String dbType = props.getProperty("db.type", "postgresql");
            this.url = props.getProperty("db." + dbType + ".url");
            this.user = props.getProperty("db." + dbType + ".user");
            this.password = props.getProperty("db." + dbType + ".password");
            
            // Загружает JDBC-драйвер для выбранной СУБД
            if ("postgresql".equalsIgnoreCase(dbType)) {
                Class.forName("org.postgresql.Driver");
            } else if ("mysql".equalsIgnoreCase(dbType)) {
                Class.forName("com.mysql.cj.jdbc.Driver");
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load database configuration", e);
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // Возвращает новое JDBC-соединение. Каждый DAO использует его в try-with-resources
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
