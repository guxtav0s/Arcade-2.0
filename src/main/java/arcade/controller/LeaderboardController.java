package arcade.controller;

import arcade.models.Leaderboard;
import arcade.models.Leaderboard.Jogo;
import arcade.models.Leaderboard.Registro;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

/** Controller da tela retrô de Leaderboard. */
public class LeaderboardController {

    @FXML private VBox boxTetris;
    @FXML private VBox boxForca;
    @FXML private VBox boxLetroso;
    @FXML private Label lblArquivo;

    private final Leaderboard leaderboard = new Leaderboard();

    @FXML
    public void initialize() {
        atualizarListas();
    }

    @FXML
    private void limparPlacar() {
        leaderboard.limpar();
        atualizarListas();
    }

    @FXML
    private void voltarMenu(ActionEvent event) throws IOException {
        Navegador.irPara(event, Tela.MENU);
    }

    private void atualizarListas() {
        preencherLista(boxTetris, leaderboard.listarPorJogo(Jogo.TETRIS));
        preencherLista(boxForca, leaderboard.listarPorJogo(Jogo.FORCA));
        preencherLista(boxLetroso, leaderboard.listarPorJogo(Jogo.LETROSO));
    }

    private void preencherLista(VBox container, List<Registro> registros) {
        container.getChildren().clear();
        if (registros.isEmpty()) {
            Label vazio = new Label("SEM RECORDES AINDA");
            vazio.getStyleClass().add("sem-registros");
            container.getChildren().add(vazio);
            return;
        }

        for (int i = 0; i < registros.size(); i++) {
            Registro registro = registros.get(i);
            HBox linha = new HBox(8);
            linha.setAlignment(Pos.CENTER_LEFT);
            linha.getStyleClass().add("linha-ranking");

            Label lblPos = new Label(String.format("%02d.", i + 1));
            lblPos.getStyleClass().add("posicao-ranking");
            if (i == 0) {
                lblPos.getStyleClass().add("ouro");
            } else if (i == 1) {
                lblPos.getStyleClass().add("prata");
            } else if (i == 2) {
                lblPos.getStyleClass().add("bronze");
            }

            Label lblNome = new Label(registro.getJogador());
            lblNome.getStyleClass().add("nome-ranking");

            Region espaco = new Region();
            HBox.setHgrow(espaco, Priority.ALWAYS);

            Label lblValor = new Label(registro.getValorFormatado());
            lblValor.getStyleClass().add("valor-ranking");

            linha.getChildren().addAll(lblPos, lblNome, espaco, lblValor);
            container.getChildren().add(linha);
        }
    }
}
