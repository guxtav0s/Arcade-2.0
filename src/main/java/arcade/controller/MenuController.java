package arcade.controller;

import arcade.models.Leaderboard;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import java.io.IOException;

/** Controller do menu: recebe os cliques e escolhe para qual tela navegar. */
public class MenuController {

    @FXML private TextField txtJogador;

    @FXML
    public void initialize() {
        txtJogador.setText(Leaderboard.getJogadorAtual());
        txtJogador.textProperty().addListener((obs, antigo, novo) -> Leaderboard.setJogadorAtual(novo));
    }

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
    private void abrirLeaderboard(ActionEvent event) throws IOException {
        Navegador.irPara(event, Tela.LEADERBOARD);
    }

    @FXML
    private void sair() {
        Platform.exit();
    }
}
