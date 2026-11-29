package arcade.models;

import arcade.models.Leaderboard.Jogo;
import arcade.models.Leaderboard.Registro;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardTest {

    @Test
    void devePersistirEOrdenarTetrisDecrescenteEOutrosJogosCrescente(@TempDir Path tempDir) {
        Path arquivo = tempDir.resolve("leaderboard.txt");
        Leaderboard lb = new Leaderboard(arquivo);

        lb.registrar(Jogo.TETRIS, "ana", 400);
        lb.registrar(Jogo.TETRIS, "bob", 1200);
        lb.registrar(Jogo.FORCA, "ana", 45);
        lb.registrar(Jogo.FORCA, "bob", 12);
        lb.registrar(Jogo.LETROSO, "bia", 28);

        assertTrue(Files.exists(arquivo));

        // Recarrega do arquivo .txt para validar persistência
        Leaderboard recarregado = new Leaderboard(arquivo);
        List<Registro> tetris = recarregado.listarPorJogo(Jogo.TETRIS);
        assertEquals(2, tetris.size());
        assertEquals("BOB", tetris.get(0).getJogador());
        assertEquals(1200, tetris.get(0).getValor());

        List<Registro> forca = recarregado.listarPorJogo(Jogo.FORCA);
        assertEquals(2, forca.size());
        assertEquals("BOB", forca.get(0).getJogador());
        assertEquals(12, forca.get(0).getValor());

        List<Registro> letroso = recarregado.listarPorJogo(Jogo.LETROSO);
        assertEquals(1, letroso.size());
        assertEquals("28 s", letroso.get(0).getValorFormatado());
    }

    @Test
    void deveLimparRegistrosDoArquivo(@TempDir Path tempDir) {
        Path arquivo = tempDir.resolve("leaderboard.txt");
        Leaderboard lb = new Leaderboard(arquivo);
        lb.registrar(Jogo.TETRIS, "ARC", 800);

        lb.limpar();

        Leaderboard recarregado = new Leaderboard(arquivo);
        assertTrue(recarregado.listarPorJogo(Jogo.TETRIS).isEmpty());
    }
}
