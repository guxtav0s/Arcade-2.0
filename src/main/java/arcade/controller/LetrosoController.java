package arcade.controller;

import arcade.models.JogoLetroso;
import arcade.models.JogoLetroso.Casa;
import arcade.models.JogoLetroso.EstadoLetra;
import arcade.models.JogoLetroso.Tentativa;
import arcade.models.Leaderboard;
import arcade.models.Leaderboard.Jogo;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;

/** Controller: recebe os eventos da View, chama o Model e atualiza a tela. */
public class LetrosoController {

    @FXML private TextField txtPalpite;
    @FXML private Button btnTentar;
    @FXML private Label lblStatus;
    @FXML private Label lblQuantidade;
    @FXML private VBox boxHistorico;

    private final JogoLetroso jogo = new JogoLetroso();
    private final Leaderboard leaderboard = new Leaderboard();
    private long inicioPartidaNs;

    private enum Tom {
        INFO("status-info"),
        ACERTO("status-acerto"),
        AVISO("status-aviso");

        private final String classeCss;

        Tom(String classeCss) {
            this.classeCss = classeCss;
        }
    }

    @FXML
    public void initialize() {
        inicioPartidaNs = System.nanoTime();
        atualizarContador();
        mostrarStatus("Digite uma palavra de 2 a 10 letras e pressione Enter.", Tom.INFO);
        txtPalpite.requestFocus();
    }

    @FXML
    private void aoTentarPalavra() {
        String entrada = txtPalpite.getText();
        txtPalpite.clear();
        txtPalpite.requestFocus();

        try {
            Tentativa tentativa = jogo.tentarPalavra(entrada);
            adicionarTentativaNaTela(tentativa);
            atualizarContador();

            if (tentativa.isAcertou()) {
                long segundos = Math.max(1L, (System.nanoTime() - inicioPartidaNs) / 1_000_000_000L);
                leaderboard.registrar(Jogo.LETROSO, Leaderboard.getJogadorAtual(), segundos);
                mostrarStatus("Parabéns! Você descobriu: " + jogo.getPalavraSecreta()
                        + " (" + segundos + "s - salvo no Leaderboard!)", Tom.ACERTO);
                txtPalpite.setDisable(true);
                btnTentar.setDisable(true);
            } else {
                mostrarStatus("Pistas atualizadas. Use as cores e as conexões para deduzir a palavra.", Tom.INFO);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarStatus(e.getMessage(), Tom.AVISO);
        }
    }

    @FXML
    private void novoJogo() {
        jogo.iniciarNovoJogo();
        inicioPartidaNs = System.nanoTime();
        boxHistorico.getChildren().clear();
        txtPalpite.clear();
        txtPalpite.setDisable(false);
        btnTentar.setDisable(false);
        atualizarContador();
        mostrarStatus("Nova palavra escolhida. O tamanho continua oculto!", Tom.INFO);
        txtPalpite.requestFocus();
    }

    @FXML
    private void voltarMenu(ActionEvent event) throws IOException {
        Navegador.irPara(event, Tela.MENU);
    }

    private void adicionarTentativaNaTela(Tentativa tentativa) {
        HBox linha = new HBox(5);
        linha.setAlignment(Pos.CENTER);
        linha.setPadding(new Insets(2, 4, 2, 4));

        for (Casa casa : tentativa.getCasas()) {
            Label bloco = new Label(String.valueOf(casa.getLetra()));
            bloco.getStyleClass().add("bloco-letra");
            bloco.getStyleClass().add(classeDaCor(casa.getEstado()));

            if (casa.isInicioPalavra()) {
                bloco.getStyleClass().add("bloco-inicio");
            }
            if (casa.isFimPalavra()) {
                bloco.getStyleClass().add("bloco-fim");
            }

            linha.getChildren().add(bloco);

            if (casa.isLigadaAProxima()) {
                Region ponte = new Region();
                ponte.getStyleClass().add("ponte-verde");
                linha.getChildren().add(ponte);
            }
        }

        boxHistorico.getChildren().add(linha);
    }

    private String classeDaCor(EstadoLetra estado) {
        switch (estado) {
            case VERDE:
                return "bloco-verde";
            case AMARELO:
                return "bloco-amarelo";
            default:
                return "bloco-cinza";
        }
    }

    private void atualizarContador() {
        lblQuantidade.setText("Palpites: " + jogo.getQuantidadeTentativas());
    }

    private void mostrarStatus(String mensagem, Tom tom) {
        for (Tom tipo : Tom.values()) {
            lblStatus.getStyleClass().remove(tipo.classeCss);
        }
        lblStatus.getStyleClass().add(tom.classeCss);
        lblStatus.setText(mensagem);
    }
}
