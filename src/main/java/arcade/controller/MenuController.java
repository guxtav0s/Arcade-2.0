package arcade.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import java.io.IOException;

/**
 * Controller do menu: recebe os cliques da View (menu-view.fxml) e decide para onde ir.
 * O menu não guarda dados, então não tem Model.
 */
public class MenuController {

    @FXML
    private void abrirForca(ActionEvent event) throws IOException {
        Navegador.irPara(event, Tela.FORCA);
    }

    @FXML
    private void sair() {
        Platform.exit();
    }
}
