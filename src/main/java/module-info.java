module cl.duoc.personaltrainer {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.personaltrainer to javafx.fxml;
    opens cl.duoc.personaltrainer.controller to javafx.fxml;
    opens cl.duoc.personaltrainer.model to javafx.base, javafx.fxml;

    exports cl.duoc.personaltrainer;
    exports cl.duoc.personaltrainer.controller;
    exports cl.duoc.personaltrainer.model;
    exports cl.duoc.personaltrainer.dao;
    exports cl.duoc.personaltrainer.repository;
    exports cl.duoc.personaltrainer.conexion;
}
