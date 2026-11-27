package arcade;

import arcade.controller.Navegador;
import arcade.controller.Tela;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        stage.setTitle("Arcade Java");
        Navegador.mostrar(stage, Tela.MENU);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
