package arcade.controller;

import arcade.models.JogoTetris;
import arcade.models.JogoTetris.TipoPeca;
import arcade.models.Leaderboard;
import arcade.models.Leaderboard.Jogo;
import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.io.IOException;

/**
 * Controller do Tetris: gerencia o loop de queda (AnimationTimer),
 * captura as teclas do jogador, chama o Model (JogoTetris) e desenha o tabuleiro.
 */
public class TetrisController {

    private static final int TAMANHO_CELULA = 28;
    private static final int TAMANHO_PREVIEW = 20;

    @FXML private BorderPane rootPane;
    @FXML private Canvas canvasTabuleiro;
    @FXML private Canvas canvasProxima;
    @FXML private Canvas canvasReserva;
    @FXML private Label lblPontuacao;
    @FXML private Label lblNivel;
    @FXML private Label lblLinhas;
    @FXML private Button btnPausar;
    @FXML private VBox overlayMensagem;
    @FXML private Label lblOverlayTitulo;
    @FXML private Label lblOverlaySubtitulo;

    private final JogoTetris jogo = new JogoTetris();
    private final Leaderboard leaderboard = new Leaderboard();
    private AnimationTimer gameLoop;
    private long ultimoTickNs;
    private boolean pontuacaoRegistrada;

    @FXML
    public void initialize() {
        configurarTecladoNaScene();
        iniciarGameLoop();
        atualizarTela();
    }

    private void configurarTecladoNaScene() {
        rootPane.sceneProperty().addListener((obs, sceneAntiga, novaScene) -> {
            if (novaScene != null) {
                registrarAtalhos(novaScene);
            }
        });
        if (rootPane.getScene() != null) {
            registrarAtalhos(rootPane.getScene());
        }
    }

    private void registrarAtalhos(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            KeyCode code = event.getCode();
            boolean tratado = true;

            switch (code) {
                case LEFT:
                case A:
                    jogo.moverEsquerda();
                    break;
                case RIGHT:
                case D:
                    jogo.moverDireita();
                    break;
                case DOWN:
                case S:
                    jogo.moverBaixo();
                    ultimoTickNs = System.nanoTime();
                    break;
                case UP:
                case W:
                    jogo.girar();
                    break;
                case SPACE:
                    jogo.quedaRapida();
                    ultimoTickNs = System.nanoTime();
                    break;
                case C:
                case SHIFT:
                    jogo.segurarPeca();
                    break;
                case P:
                    jogo.alternarPausa();
                    break;
                default:
                    tratado = false;
                    break;
            }

            if (tratado) {
                event.consume();
                atualizarTela();
            }
        });
    }

    private void iniciarGameLoop() {
        ultimoTickNs = System.nanoTime();
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (jogo.isGameOver() || jogo.isPausado()) {
                    ultimoTickNs = now;
                    return;
                }
                long intervaloNs = jogo.getIntervaloQuedaMs() * 1_000_000L;
                if (now - ultimoTickNs >= intervaloNs) {
                    jogo.moverBaixo();
                    ultimoTickNs = now;
                    atualizarTela();
                }
            }
        };
        gameLoop.start();
    }

    @FXML
    private void novoJogo() {
        jogo.iniciarNovoJogo();
        pontuacaoRegistrada = false;
        ultimoTickNs = System.nanoTime();
        atualizarTela();
    }

    @FXML
    private void alternarPausa() {
        jogo.alternarPausa();
        ultimoTickNs = System.nanoTime();
        atualizarTela();
    }

    @FXML
    private void voltarMenu(ActionEvent event) throws IOException {
        if (gameLoop != null) {
            gameLoop.stop();
        }
        Navegador.irPara(event, Tela.MENU);
    }

    private void atualizarTela() {
        desenharTabuleiro();
        desenharPecaNoCanvas(canvasProxima, jogo.getProximaPeca());
        desenharPecaNoCanvas(canvasReserva, jogo.getPecaReservada());
        lblPontuacao.setText(String.valueOf(jogo.getPontuacao()));
        lblNivel.setText(String.valueOf(jogo.getNivel()));
        lblLinhas.setText(String.valueOf(jogo.getLinhasEliminadas()));

        if (jogo.isGameOver()) {
            registrarPontuacaoSeNecessario();
            btnPausar.setDisable(true);
            btnPausar.setText("PAUSAR");
            overlayMensagem.setVisible(true);
            lblOverlayTitulo.setText("FIM DE JOGO");
            lblOverlaySubtitulo.setText("Pontuação final: " + jogo.getPontuacao()
                    + "\nSalvo no Leaderboard!\nClique em NOVO JOGO para tentar de novo.");
        } else if (jogo.isPausado()) {
            btnPausar.setDisable(false);
            btnPausar.setText("RETOMAR");
            overlayMensagem.setVisible(true);
            lblOverlayTitulo.setText("PAUSADO");
            lblOverlaySubtitulo.setText("Pressione P ou clique em RETOMAR.");
        } else {
            btnPausar.setDisable(false);
            btnPausar.setText("PAUSAR");
            overlayMensagem.setVisible(false);
        }
    }

    private void desenharTabuleiro() {
        GraphicsContext gc = canvasTabuleiro.getGraphicsContext2D();
        double largura = canvasTabuleiro.getWidth();
        double altura = canvasTabuleiro.getHeight();

        gc.setFill(Color.web("#14141f"));
        gc.fillRect(0, 0, largura, altura);

        // Grade de fundo
        gc.setStroke(Color.web("#222538"));
        gc.setLineWidth(1);
        for (int c = 0; c <= JogoTetris.LARGURA; c++) {
            double x = c * TAMANHO_CELULA;
            gc.strokeLine(x, 0, x, altura);
        }
        for (int l = 0; l <= JogoTetris.ALTURA; l++) {
            double y = l * TAMANHO_CELULA;
            gc.strokeLine(0, y, largura, y);
        }

        // Blocos já fixados no tabuleiro
        for (int l = 0; l < JogoTetris.ALTURA; l++) {
            for (int c = 0; c < JogoTetris.LARGURA; c++) {
                TipoPeca peca = jogo.getCelula(l, c);
                if (peca != null) {
                    desenharBloco(gc, c * TAMANHO_CELULA, l * TAMANHO_CELULA, TAMANHO_CELULA,
                            Color.web(peca.getCorHex()), 1.0);
                }
            }
        }

        if (!jogo.isGameOver()) {
            boolean[][] forma = jogo.getFormaAtual();
            Color corPeca = Color.web(jogo.getPecaAtual().getCorHex());

            // Peça fantasma (projeção de onde a peça vai cair)
            int linhaFantasma = jogo.calcularLinhaFantasma();
            if (linhaFantasma != jogo.getPecaLinha()) {
                desenharForma(gc, forma, linhaFantasma, jogo.getPecaColuna(), corPeca, 0.22);
            }

            // Peça atual
            desenharForma(gc, forma, jogo.getPecaLinha(), jogo.getPecaColuna(), corPeca, 1.0);
        }
    }

    private void desenharForma(GraphicsContext gc, boolean[][] forma, int linhaBase, int colunaBase,
                               Color cor, double opacidade) {
        for (int l = 0; l < forma.length; l++) {
            for (int c = 0; c < forma[l].length; c++) {
                if (forma[l][c]) {
                    int tabL = linhaBase + l;
                    int tabC = colunaBase + c;
                    if (tabL >= 0) {
                        desenharBloco(gc, tabC * TAMANHO_CELULA, tabL * TAMANHO_CELULA,
                                TAMANHO_CELULA, cor, opacidade);
                    }
                }
            }
        }
    }

    private void registrarPontuacaoSeNecessario() {
        if (!pontuacaoRegistrada && jogo.getPontuacao() > 0) {
            leaderboard.registrar(Jogo.TETRIS, Leaderboard.getJogadorAtual(), jogo.getPontuacao());
            pontuacaoRegistrada = true;
        }
    }

    private void desenharPecaNoCanvas(Canvas canvas, TipoPeca peca) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double largura = canvas.getWidth();
        double altura = canvas.getHeight();

        gc.setFill(Color.web("#14141f"));
        gc.fillRect(0, 0, largura, altura);

        if (peca == null) {
            return;
        }

        boolean[][] forma = peca.getFormaCopia();
        int minL = forma.length, maxL = -1;
        int minC = forma[0].length, maxC = -1;
        for (int l = 0; l < forma.length; l++) {
            for (int c = 0; c < forma[l].length; c++) {
                if (forma[l][c]) {
                    minL = Math.min(minL, l);
                    maxL = Math.max(maxL, l);
                    minC = Math.min(minC, c);
                    maxC = Math.max(maxC, c);
                }
            }
        }

        double larguraPeca = (maxC - minC + 1) * TAMANHO_PREVIEW;
        double alturaPeca = (maxL - minL + 1) * TAMANHO_PREVIEW;
        double offsetX = (largura - larguraPeca) / 2.0;
        double offsetY = (altura - alturaPeca) / 2.0;

        Color cor = Color.web(peca.getCorHex());
        for (int l = minL; l <= maxL; l++) {
            for (int c = minC; c <= maxC; c++) {
                if (forma[l][c]) {
                    double x = offsetX + (c - minC) * TAMANHO_PREVIEW;
                    double y = offsetY + (l - minL) * TAMANHO_PREVIEW;
                    desenharBloco(gc, x, y, TAMANHO_PREVIEW, cor, 1.0);
                }
            }
        }
    }

    private void desenharBloco(GraphicsContext gc, double x, double y, double tamanho,
                               Color cor, double opacidade) {
        gc.save();
        gc.setGlobalAlpha(opacidade);
        gc.setFill(cor);
        gc.fillRoundRect(x + 1, y + 1, tamanho - 2, tamanho - 2, 5, 5);

        gc.setStroke(cor.brighter());
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(x + 1.5, y + 1.5, tamanho - 3, tamanho - 3, 5, 5);
        gc.restore();
    }
}
