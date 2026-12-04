module com.duoc.panaderia {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
    requires com.oracle.database.jdbc;

    opens com.duoc.panaderia to javafx.fxml;
    exports com.duoc.panaderia;
    exports com.duoc.panaderia.controller;
    opens com.duoc.panaderia.controller to javafx.fxml;

    opens com.duoc.panaderia.model to javafx.base; // necesario para PropertyValueFactory
}
