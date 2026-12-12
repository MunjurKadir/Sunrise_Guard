module com.example.sunrise_guard {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    exports com.example.sunrise_guard.main;
    exports com.example.sunrise_guard.model;
    exports com.example.sunrise_guard.service;
    exports com.example.sunrise_guard.ui;

    opens com.example.sunrise_guard.ui to javafx.fxml;
    opens com.example.sunrise_guard.model to javafx.base;
}
