package arcade.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import java.io.IOException;

/** Controller do menu: recebe os cliques e escolhe para qual tela navegar. */
public class MenuController {

    @FXML
    private void abrirForca(ActionEvent event) throws IOException {
        Navegador.irPara(event, Tela.FORCA);
    }

    @FXML
    private void abrirLetroso(ActionEvent event) throws IOException {
        Navegador.irPara(event, Tela.LETROSO);
    }

    @FXML
    private void abrirTetris(ActionEvent event) throws IOException {
        Navegador.irPara(event, Tela.TETRIS);
    }

    @FXML
    private void sair() {
        Platform.exit();
    }
}
