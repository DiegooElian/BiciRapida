module cl.bicirapida {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.bicirapida to javafx.fxml;
    opens cl.bicirapida.controller to javafx.fxml;
    opens cl.bicirapida.model to javafx.base;

    exports cl.bicirapida;
    exports cl.bicirapida.model;
    exports cl.bicirapida.controller;
    exports cl.bicirapida.persistence;
}