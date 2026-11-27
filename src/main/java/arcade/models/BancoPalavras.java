package arcade.models;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;

/**
 * Model: as palavras disponíveis para o Jogo da Forca.
 * Lê o arquivo data/palavras.txt e entrega uma palavra por vez, sem repetir
 * até que todas tenham sido usadas.
 */
public class BancoPalavras {

    private static final String ARQUIVO = "/data/palavras.txt";

    /** List: todas as palavras, em ordem, já sem repetidas. */
    private final List<String> palavras;

    /** Queue: palavras que ainda não saíram nesta rodada (primeiro a entrar, primeiro a sair). */
    private final Queue<String> fila = new ArrayDeque<>();

    public BancoPalavras() {
        this(lerArquivo());
    }

    public BancoPalavras(Collection<String> origem) {
        // Set: descarta palavras repetidas e mantém a ordem de chegada
        Set<String> unicas = new LinkedHashSet<>();
        for (String palavra : origem) {
            if (palavra != null && !palavra.trim().isEmpty()) {
                unicas.add(palavra.trim().toUpperCase());
            }
        }
        // Set não tem get(i); por isso voltamos para uma List
        this.palavras = new ArrayList<>(unicas);
    }

    /** Devolve a próxima palavra da fila; quando a fila acaba, embaralha tudo de novo. */
    public String proximaPalavra() {
        if (palavras.isEmpty()) {
            throw new IllegalStateException("Arquivo palavras.txt vazio ou não encontrado!");
        }
        if (fila.isEmpty()) {
            reabastecerFila();
        }
        return fila.poll();
    }

    private void reabastecerFila() {
        List<String> embaralhadas = new ArrayList<>(palavras);
        Collections.shuffle(embaralhadas);
        fila.addAll(embaralhadas);
    }

    private static List<String> lerArquivo() {
        List<String> lista = new ArrayList<>();
        InputStream is = BancoPalavras.class.getResourceAsStream(ARQUIVO);

        if (is != null) {
            try (Scanner leitor = new Scanner(is, StandardCharsets.UTF_8)) {
                while (leitor.hasNextLine()) {
                    String linha = leitor.nextLine().trim();
                    if (!linha.isEmpty()) {
                        lista.add(linha);
                    }
                }
            }
        }
        return lista;
    }
}
