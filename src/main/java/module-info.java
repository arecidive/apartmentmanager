module com.example.apartmentmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    opens com.apartmentmanager to javafx.fxml;
    opens com.apartmentmanager.controllers to javafx.fxml;
    opens com.apartmentmanager.models to javafx.fxml;
    exports com.apartmentmanager;
    exports com.apartmentmanager.controllers;
    exports com.apartmentmanager.models;
}
