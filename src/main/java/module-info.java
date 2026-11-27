module org.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    exports arcade;
    exports arcade.models;
    exports arcade.controller;

    // o FXMLLoader precisa de acesso por reflexão aos controllers (@FXML)
    opens arcade.controller to javafx.fxml;
}
