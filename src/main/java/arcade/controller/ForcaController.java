package arcade.controller;

import arcade.models.BancoPalavras;
import arcade.models.JogoForca;
import arcade.models.Leaderboard;
import arcade.models.Leaderboard.Jogo;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Controller da Forca: recebe os eventos da View (forca-view.fxml),
 * consulta/atualiza o Model (JogoForca) e atualiza a View com o resultado.
 */
public class ForcaController {

    // View: componentes injetados pelo FXMLLoader a partir dos fx:id
    @FXML private Label lblTentativas;
    @FXML private Label lblPalavra;
    @FXML private Label lblLetrasTentadas;
    @FXML private Label lblStatus;
    @FXML private TextField txtLetra;
    @FXML private Button btnTentar;
    @FXML private Button btnNovoJogo;

    // Model: as regras e o estado do jogo
    private final JogoForca jogo = new JogoForca(new BancoPalavras());
    private final Leaderboard leaderboard = new Leaderboard();
    private long inicioPartidaNs;

    /**
     * Tipos de mensagem. O Controller só escolhe a classe CSS;
     * as cores ficam em css/forca-style.css.
     */
    private enum Tom {
        INFO("status-info"),
        ACERTO("status-acerto"),
        ERRO("status-erro"),
        AVISO("status-aviso");

        private final String classeCss;

        Tom(String classeCss) {
            this.classeCss = classeCss;
        }
    }

    @FXML
    public void initialize() {
        iniciarNovoJogo();
    }

    @FXML
    private void iniciarNovoJogo() {
        try {
            jogo.iniciarNovoJogo();
            inicioPartidaNs = System.nanoTime();
            txtLetra.setDisable(false);
            btnTentar.setDisable(false);
            btnNovoJogo.setVisible(false);
            mostrarAviso("Digite uma letra e aperte Enter!", Tom.INFO);
            atualizarTela();
            txtLetra.requestFocus();
        } catch (IllegalStateException e) {
            mostrarAviso(e.getMessage(), Tom.ERRO);
            txtLetra.setDisable(true);
            btnTentar.setDisable(true);
        }
    }

    @FXML
    private void aoTentarLetra() {
        String entrada = txtLetra.getText();
        txtLetra.clear();
        txtLetra.requestFocus();

        try {
            boolean acertouLetra = jogo.tentarLetra(entrada);
            if (acertouLetra) {
                mostrarAviso("Boa! A letra pertence à palavra.", Tom.ACERTO);
            } else {
                mostrarAviso("Ops! Essa letra não está na palavra.", Tom.ERRO);
            }
        } catch (IllegalArgumentException e) {
            mostrarAviso(e.getMessage(), Tom.AVISO);
            return;
        }

        atualizarTela();
        verificarFimDeJogo();
    }

    @FXML
    private void voltarMenu(ActionEvent event) throws IOException {
        Navegador.irPara(event, Tela.MENU);
    }

    private void verificarFimDeJogo() {
        if (jogo.isVitoria()) {
            long segundos = Math.max(1L, (System.nanoTime() - inicioPartidaNs) / 1_000_000_000L);
            leaderboard.registrar(Jogo.FORCA, Leaderboard.getJogadorAtual(), segundos);
            mostrarAviso("PARABÉNS! Você acertou: " + jogo.getPalavraSecreta()
                    + " (" + segundos + "s - salvo no Leaderboard!)", Tom.ACERTO);
            encerrarPartida();
        } else if (jogo.isDerrota()) {
            mostrarAviso("GAME OVER! A palavra era: " + jogo.getPalavraSecreta(), Tom.ERRO);
            encerrarPartida();
        }
    }

    private void encerrarPartida() {
        txtLetra.setDisable(true);
        btnTentar.setDisable(true);
        btnNovoJogo.setVisible(true);
    }

    private void atualizarTela() {
        lblPalavra.setText(espacarLetras(jogo.getProgresso()));
        lblTentativas.setText("Tentativas: " + jogo.getTentativas());
        lblLetrasTentadas.setText("Letras tentadas: " + jogo.getLetrasTentadas());
    }

    // "A__A" -> "A _ _ A": como a palavra aparece na tela é assunto da View, não do Model
    private String espacarLetras(String progresso) {
        StringBuilder sb = new StringBuilder();
        for (char c : progresso.toCharArray()) {
            sb.append(c).append(' ');
        }
        return sb.toString().trim();
    }

    private void mostrarAviso(String mensagem, Tom tom) {
        // remove a classe do aviso anterior e põe a nova (sem mexer em "label" e "texto-status")
        for (Tom t : Tom.values()) {
            lblStatus.getStyleClass().remove(t.classeCss);
        }
        lblStatus.getStyleClass().add(tom.classeCss);
        lblStatus.setText(mensagem);
    }
}
