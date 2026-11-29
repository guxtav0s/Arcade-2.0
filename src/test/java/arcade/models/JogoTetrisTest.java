package arcade.models;

import arcade.models.JogoTetris.TipoPeca;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JogoTetrisTest {

    @Test
    void deveIniciarComEstadoLimpoEPecaAtiva() {
        JogoTetris jogo = new JogoTetris(List.of(TipoPeca.T, TipoPeca.I));

        assertEquals(TipoPeca.T, jogo.getPecaAtual());
        assertEquals(TipoPeca.I, jogo.getProximaPeca());
        assertEquals(0, jogo.getPontuacao());
        assertEquals(0, jogo.getLinhasEliminadas());
        assertEquals(1, jogo.getNivel());
        assertFalse(jogo.isGameOver());
        assertFalse(jogo.isPausado());
    }

    @Test
    void deveRespeitarLimitesLateraisAoMover() {
        JogoTetris jogo = new JogoTetris(List.of(TipoPeca.O));

        // Move até a borda esquerda
        while (jogo.moverEsquerda()) {
            // continua até encostar
        }
        assertEquals(0, jogo.getPecaColuna());
        assertFalse(jogo.moverEsquerda());

        // Move até a borda direita (peça O tem largura 2 -> coluna máxima 8)
        while (jogo.moverDireita()) {
            // continua até encostar
        }
        assertEquals(JogoTetris.LARGURA - 2, jogo.getPecaColuna());
        assertFalse(jogo.moverDireita());
    }

    @Test
    void deveGirarPecaComWallKickPertoDaBorda() {
        JogoTetris jogo = new JogoTetris(List.of(TipoPeca.I));

        // Gira para vertical e encosta na borda esquerda
        assertTrue(jogo.girar());
        while (jogo.moverEsquerda()) {
            // encosta na esquerda
        }
        assertTrue(jogo.girar(), "Deve conseguir girar aplicando deslocamento lateral (wall kick)");
        assertTrue(jogo.getPecaColuna() >= 0);
    }

    @Test
    void deveEliminarLinhaCompletaESomarPontos() {
        // Preenche uma linha completa no fundo usando 5 peças O lado a lado (5 * 2 = 10 colunas)
        // Na verdade cada peça O tem 2 linhas de altura, então 5 peças O preenchem 2 linhas completas!
        JogoTetris jogo = new JogoTetris(List.of(TipoPeca.O));

        int[] colunasAlvo = {0, 2, 4, 6, 8};
        for (int alvo : colunasAlvo) {
            while (jogo.getPecaColuna() > alvo) {
                jogo.moverEsquerda();
            }
            while (jogo.getPecaColuna() < alvo) {
                jogo.moverDireita();
            }
            jogo.quedaRapida();
        }

        assertEquals(2, jogo.getLinhasEliminadas());
        assertTrue(jogo.getPontuacao() >= 300);
        // Após eliminar as 2 linhas, a última linha do tabuleiro deve estar vazia
        for (int c = 0; c < JogoTetris.LARGURA; c++) {
            assertNull(jogo.getCelula(JogoTetris.ALTURA - 1, c));
        }
    }

    @Test
    void deveBloquearMovimentosQuandoPausado() {
        JogoTetris jogo = new JogoTetris(List.of(TipoPeca.T));
        int colunaInicial = jogo.getPecaColuna();

        jogo.alternarPausa();
        assertTrue(jogo.isPausado());
        assertFalse(jogo.moverEsquerda());
        assertFalse(jogo.moverDireita());
        assertFalse(jogo.moverBaixo());
        assertFalse(jogo.girar());
        assertEquals(0, jogo.quedaRapida());
        assertEquals(colunaInicial, jogo.getPecaColuna());

        jogo.alternarPausa();
        assertFalse(jogo.isPausado());
        assertTrue(jogo.moverEsquerda());
    }

    @Test
    void deveEncerrarQuandoPecasAtingemOTopo() {
        JogoTetris jogo = new JogoTetris(List.of(TipoPeca.O));

        int limiteSeguranca = 20;
        while (!jogo.isGameOver() && limiteSeguranca-- > 0) {
            jogo.quedaRapida();
        }

        assertTrue(jogo.isGameOver());
        assertFalse(jogo.moverBaixo());
    }

    @Test
    void deveSegurarETrocarPecaApenasUmaVezPorJogada() {
        JogoTetris jogo = new JogoTetris(List.of(TipoPeca.T, TipoPeca.I, TipoPeca.L));

        assertEquals(TipoPeca.T, jogo.getPecaAtual());
        assertNull(jogo.getPecaReservada());

        // Primeiro hold guarda T e puxa I (próxima)
        assertTrue(jogo.segurarPeca());
        assertEquals(TipoPeca.T, jogo.getPecaReservada());
        assertEquals(TipoPeca.I, jogo.getPecaAtual());
        assertEquals(TipoPeca.L, jogo.getProximaPeca());

        // Não pode segurar novamente antes de fixar a peça
        assertFalse(jogo.segurarPeca());

        // Após fixar a peça, pode trocar I por T
        jogo.quedaRapida();
        assertTrue(jogo.segurarPeca());
        assertEquals(TipoPeca.T, jogo.getPecaAtual());
    }
}
