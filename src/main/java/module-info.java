module com.library {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.library.ui to javafx.fxml;
    opens com.library.model to javafx.base;

    exports com.library.ui;
    exports com.library.model;
    exports com.library.service;
    exports com.library.dao;
    exports com.library.observer;
    exports com.library.util;
}
