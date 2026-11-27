package arcade.models;

import arcade.models.JogoLetroso.EstadoLetra;
import arcade.models.JogoLetroso.Tentativa;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JogoLetrosoTest {

    @Test
    void palpiteIgualARespostaDeveVencer() {
        JogoLetroso jogo = new JogoLetroso(List.of("CASA", "MESA", "SACO"));

        Tentativa resultado = jogo.tentarPalavra("casa");

        assertTrue(resultado.isAcertou());
        assertTrue(jogo.isPartidaEncerrada());
        assertEquals(4, resultado.getCasas().size());
        for (var casa : resultado.getCasas()) {
            assertEquals(EstadoLetra.VERDE, casa.getEstado());
        }
    }

    @Test
    void letraPresenteForaDaOrdemDeveFicarAmarela() {
        JogoLetroso jogo = new JogoLetroso(List.of("CASA", "MESA", "SACO"));

        Tentativa resultado = jogo.tentarPalavra("SACO");

        assertEquals(EstadoLetra.VERDE, resultado.getCasas().get(0).getEstado());
        assertEquals(EstadoLetra.VERDE, resultado.getCasas().get(1).getEstado());
        assertEquals(EstadoLetra.AMARELO, resultado.getCasas().get(2).getEstado());
        assertEquals(EstadoLetra.CINZA, resultado.getCasas().get(3).getEstado());
    }

    @Test
    void naoDeveAceitarPalpiteRepetido() {
        JogoLetroso jogo = new JogoLetroso(List.of("CASA", "MESA", "SACO"));

        jogo.tentarPalavra("MESA");

        assertThrows(IllegalArgumentException.class, () -> jogo.tentarPalavra("mesa"));
    }

    @Test
    void deveMarcarInicioFimEConexaoNaPalavraCorreta() {
        JogoLetroso jogo = new JogoLetroso(List.of("CASA", "MESA", "SACO"));

        Tentativa resultado = jogo.tentarPalavra("CASA");

        assertTrue(resultado.getCasas().get(0).isInicioPalavra());
        assertTrue(resultado.getCasas().get(3).isFimPalavra());
        assertTrue(resultado.getCasas().get(0).isLigadaAProxima());
    }
}
