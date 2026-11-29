package arcade.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Model do Tetris: mantém o tabuleiro (10x20), a peça atual, a próxima peça,
 * pontuação, nível, linhas eliminadas e as regras de movimentação/rotação.
 * Sem dependências de JavaFX para facilitar testes unitários.
 */
public class JogoTetris {

    public static final int LARGURA = 10;
    public static final int ALTURA = 20;

    /** Tipos clássicos de tetraminós com forma inicial e cor neon do Arcade. */
    public enum TipoPeca {
        I(new boolean[][]{
                {false, false, false, false},
                {true, true, true, true},
                {false, false, false, false},
                {false, false, false, false}
        }, "#00ffcc"),
        O(new boolean[][]{
                {true, true},
                {true, true}
        }, "#FAEB92"),
        T(new boolean[][]{
                {false, true, false},
                {true, true, true},
                {false, false, false}
        }, "#bd93f9"),
        S(new boolean[][]{
                {false, true, true},
                {true, true, false},
                {false, false, false}
        }, "#50fa7b"),
        Z(new boolean[][]{
                {true, true, false},
                {false, true, true},
                {false, false, false}
        }, "#ff5555"),
        J(new boolean[][]{
                {true, false, false},
                {true, true, true},
                {false, false, false}
        }, "#7aa2f7"),
        L(new boolean[][]{
                {false, false, true},
                {true, true, true},
                {false, false, false}
        }, "#ffb86c");

        private final boolean[][] forma;
        private final String corHex;

        TipoPeca(boolean[][] forma, String corHex) {
            this.forma = forma;
            this.corHex = corHex;
        }

        public boolean[][] getFormaCopia() {
            return copiarMatriz(forma);
        }

        public String getCorHex() {
            return corHex;
        }
    }

    private final TipoPeca[][] tabuleiro = new TipoPeca[ALTURA][LARGURA];
    private final Random random = new Random();
    private final List<TipoPeca> sacola = new ArrayList<>();
    private final List<TipoPeca> sequenciaFixa;
    private int indiceSequencia;

    private TipoPeca pecaAtual;
    private boolean[][] formaAtual;
    private int pecaLinha;
    private int pecaColuna;

    private TipoPeca proximaPeca;
    private TipoPeca pecaReservada;
    private boolean jaSegurouNestaJogada;
    private int pontuacao;
    private int linhasEliminadas;
    private int nivel;
    private boolean gameOver;
    private boolean pausado;

    public JogoTetris() {
        this.sequenciaFixa = null;
        iniciarNovoJogo();
    }

    /** Construtor determinístico para testes unitários. */
    public JogoTetris(List<TipoPeca> sequenciaFixa) {
        if (sequenciaFixa == null || sequenciaFixa.isEmpty()) {
            throw new IllegalArgumentException("A sequência de peças não pode ser vazia.");
        }
        this.sequenciaFixa = List.copyOf(sequenciaFixa);
        iniciarNovoJogo();
    }

    public void iniciarNovoJogo() {
        for (int l = 0; l < ALTURA; l++) {
            for (int c = 0; c < LARGURA; c++) {
                tabuleiro[l][c] = null;
            }
        }
        sacola.clear();
        indiceSequencia = 0;
        pontuacao = 0;
        linhasEliminadas = 0;
        nivel = 1;
        gameOver = false;
        pausado = false;
        pecaReservada = null;
        jaSegurouNestaJogada = false;

        proximaPeca = sortearProximaPeca();
        gerarNovaPeca();
        jaSegurouNestaJogada = false;
    }

    public boolean moverEsquerda() {
        if (!podeAgir()) {
            return false;
        }
        if (posicaoValida(formaAtual, pecaLinha, pecaColuna - 1)) {
            pecaColuna--;
            return true;
        }
        return false;
    }

    public boolean moverDireita() {
        if (!podeAgir()) {
            return false;
        }
        if (posicaoValida(formaAtual, pecaLinha, pecaColuna + 1)) {
            pecaColuna++;
            return true;
        }
        return false;
    }

    /**
     * Move a peça uma linha para baixo. Se houver colisão, fixa a peça no tabuleiro,
     * elimina linhas completas e gera a próxima peça.
     *
     * @return true se a peça desceu; false se foi fixada ou o jogo está pausado/encerrado.
     */
    public boolean moverBaixo() {
        if (!podeAgir()) {
            return false;
        }
        if (posicaoValida(formaAtual, pecaLinha + 1, pecaColuna)) {
            pecaLinha++;
            return true;
        }
        fixarEGerarProxima();
        return false;
    }

    /**
     * Queda rápida (hard drop): leva a peça até a posição mais baixa possível e a fixa.
     *
     * @return quantidade de linhas percorridas na queda.
     */
    public int quedaRapida() {
        if (!podeAgir()) {
            return 0;
        }
        int linhasPercorridas = 0;
        while (posicaoValida(formaAtual, pecaLinha + 1, pecaColuna)) {
            pecaLinha++;
            linhasPercorridas++;
        }
        pontuacao += linhasPercorridas * 2;
        fixarEGerarProxima();
        return linhasPercorridas;
    }

    /**
     * Gira a peça atual 90 graus no sentido horário, aplicando pequenos deslocamentos
     * laterais (wall kick) quando necessário perto das bordas.
     */
    public boolean girar() {
        if (!podeAgir() || pecaAtual == TipoPeca.O) {
            return false;
        }
        boolean[][] rotacionada = rotacionarHorario(formaAtual);
        int[] deslocamentos = {0, -1, 1, -2, 2};
        for (int dx : deslocamentos) {
            if (posicaoValida(rotacionada, pecaLinha, pecaColuna + dx)) {
                formaAtual = rotacionada;
                pecaColuna += dx;
                return true;
            }
        }
        return false;
    }

    public void alternarPausa() {
        if (!gameOver) {
            pausado = !pausado;
        }
    }

    /**
     * Segura a peça atual na reserva para usar depois (ou troca com a peça já reservada).
     * Só pode ser usado uma vez por peça colocada no tabuleiro.
     */
    public boolean segurarPeca() {
        if (!podeAgir() || jaSegurouNestaJogada) {
            return false;
        }
        jaSegurouNestaJogada = true;
        if (pecaReservada == null) {
            pecaReservada = pecaAtual;
            gerarNovaPeca();
        } else {
            TipoPeca anterior = pecaAtual;
            pecaAtual = pecaReservada;
            pecaReservada = anterior;
            posicionarPecaNoTopo();
        }
        return true;
    }

    /** Calcula a linha onde a peça atual pararia se caísse direto (peça fantasma). */
    public int calcularLinhaFantasma() {
        int linha = pecaLinha;
        while (posicaoValida(formaAtual, linha + 1, pecaColuna)) {
            linha++;
        }
        return linha;
    }

    /** Intervalo de queda automática em milissegundos, acelerando conforme o nível sobe. */
    public long getIntervaloQuedaMs() {
        return Math.max(100L, 700L - (nivel - 1L) * 60L);
    }

    private boolean podeAgir() {
        return !gameOver && !pausado;
    }

    private void fixarEGerarProxima() {
        for (int l = 0; l < formaAtual.length; l++) {
            for (int c = 0; c < formaAtual[l].length; c++) {
                if (formaAtual[l][c]) {
                    int tabL = pecaLinha + l;
                    int tabC = pecaColuna + c;
                    if (tabL >= 0 && tabL < ALTURA && tabC >= 0 && tabC < LARGURA) {
                        tabuleiro[tabL][tabC] = pecaAtual;
                    }
                }
            }
        }

        int removidas = limparLinhasCompletas();
        if (removidas > 0) {
            linhasEliminadas += removidas;
            pontuacao += calcularPontosLinhas(removidas) * nivel;
            nivel = 1 + (linhasEliminadas / 10);
        }

        gerarNovaPeca();
        jaSegurouNestaJogada = false;
    }

    private int limparLinhasCompletas() {
        int removidas = 0;
        for (int l = ALTURA - 1; l >= 0; l--) {
            if (linhaCompleta(l)) {
                removerLinha(l);
                removidas++;
                l++; // reavalia o mesmo índice após descer as linhas superiores
            }
        }
        return removidas;
    }

    private boolean linhaCompleta(int linha) {
        for (int c = 0; c < LARGURA; c++) {
            if (tabuleiro[linha][c] == null) {
                return false;
            }
        }
        return true;
    }

    private void removerLinha(int linhaAlvo) {
        for (int l = linhaAlvo; l > 0; l--) {
            System.arraycopy(tabuleiro[l - 1], 0, tabuleiro[l], 0, LARGURA);
        }
        for (int c = 0; c < LARGURA; c++) {
            tabuleiro[0][c] = null;
        }
    }

    private int calcularPontosLinhas(int quantidade) {
        switch (quantidade) {
            case 1:
                return 100;
            case 2:
                return 300;
            case 3:
                return 500;
            case 4:
                return 800;
            default:
                return quantidade * 200;
        }
    }

    private void gerarNovaPeca() {
        pecaAtual = proximaPeca;
        proximaPeca = sortearProximaPeca();
        posicionarPecaNoTopo();
    }

    private void posicionarPecaNoTopo() {
        formaAtual = pecaAtual.getFormaCopia();
        pecaLinha = 0;
        pecaColuna = (LARGURA - formaAtual[0].length) / 2;

        if (!posicaoValida(formaAtual, pecaLinha, pecaColuna)) {
            gameOver = true;
        }
    }

    private TipoPeca sortearProximaPeca() {
        if (sequenciaFixa != null) {
            TipoPeca peca = sequenciaFixa.get(indiceSequencia % sequenciaFixa.size());
            indiceSequencia++;
            return peca;
        }
        if (sacola.isEmpty()) {
            Collections.addAll(sacola, TipoPeca.values());
            Collections.shuffle(sacola, random);
        }
        return sacola.remove(sacola.size() - 1);
    }

    private boolean posicaoValida(boolean[][] forma, int linhaBase, int colunaBase) {
        for (int l = 0; l < forma.length; l++) {
            for (int c = 0; c < forma[l].length; c++) {
                if (!forma[l][c]) {
                    continue;
                }
                int tabL = linhaBase + l;
                int tabC = colunaBase + c;
                if (tabC < 0 || tabC >= LARGURA || tabL >= ALTURA) {
                    return false;
                }
                if (tabL >= 0 && tabuleiro[tabL][tabC] != null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean[][] rotacionarHorario(boolean[][] matriz) {
        int n = matriz.length;
        boolean[][] resultado = new boolean[n][n];
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                resultado[c][n - 1 - l] = matriz[l][c];
            }
        }
        return resultado;
    }

    private static boolean[][] copiarMatriz(boolean[][] original) {
        boolean[][] copia = new boolean[original.length][];
        for (int i = 0; i < original.length; i++) {
            copia[i] = original[i].clone();
        }
        return copia;
    }

    public TipoPeca getCelula(int linha, int coluna) {
        return tabuleiro[linha][coluna];
    }

    public TipoPeca getPecaAtual() {
        return pecaAtual;
    }

    public boolean[][] getFormaAtual() {
        return copiarMatriz(formaAtual);
    }

    public int getPecaLinha() {
        return pecaLinha;
    }

    public int getPecaColuna() {
        return pecaColuna;
    }

    public TipoPeca getProximaPeca() {
        return proximaPeca;
    }

    public TipoPeca getPecaReservada() {
        return pecaReservada;
    }

    public boolean isJaSegurouNestaJogada() {
        return jaSegurouNestaJogada;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getLinhasEliminadas() {
        return linhasEliminadas;
    }

    public int getNivel() {
        return nivel;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isPausado() {
        return pausado;
    }
}
