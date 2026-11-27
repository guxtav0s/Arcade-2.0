package arcade.models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Model: estado e regras de uma partida do Jogo da Forca.
 * Não conhece a View nem o Controller (não importa nada de javafx),
 * então pode ser testado sem abrir janela.
 */
public class JogoForca {

    public static final int MAX_TENTATIVAS = 6;

    private final BancoPalavras banco;

    private String palavraSecreta;
    private char[] progresso;
    private int tentativas;

    /** Set: cada letra só pode ser tentada uma vez. LinkedHashSet guarda na ordem em que foram tentadas. */
    private final Set<Character> letrasTentadas = new LinkedHashSet<>();

    /** Map: letra -> posições onde ela aparece na palavra secreta (BANANA: A=[1, 3, 5], N=[2, 4], B=[0]). */
    private final Map<Character, List<Integer>> posicoes = new HashMap<>();

    public JogoForca(BancoPalavras banco) {
        this.banco = banco;
    }

    /** Sorteia a próxima palavra e zera a partida. Lança IllegalStateException se não há palavras. */
    public void iniciarNovoJogo() {
        palavraSecreta = banco.proximaPalavra();

        progresso = new char[palavraSecreta.length()];
        Arrays.fill(progresso, '_');

        tentativas = MAX_TENTATIVAS;
        letrasTentadas.clear();
        indexarPosicoes();
    }

    /**
     * Valida a entrada e joga a letra.
     *
     * @return true se a letra está na palavra, false se errou
     * @throws IllegalArgumentException se a entrada for vazia, maior que uma letra,
     *                                  não for letra ou já tiver sido tentada
     */
    public boolean tentarLetra(String entrada) {
        char letra = validar(entrada);

        // add devolve false quando o valor já estava no Set
        if (!letrasTentadas.add(letra)) {
            throw new IllegalArgumentException("Você já tentou a letra " + letra + "!");
        }

        // get devolve null quando a chave não existe: a letra não está na palavra
        List<Integer> indices = posicoes.get(letra);
        if (indices == null) {
            tentativas--;
            return false;
        }

        for (int i : indices) {
            progresso[i] = letra;
        }
        return true;
    }

    private char validar(String entrada) {
        if (entrada == null || entrada.trim().isEmpty()) {
            throw new IllegalArgumentException("A entrada não pode ser vazia!");
        }

        String limpa = entrada.trim().toUpperCase();
        if (limpa.length() > 1) {
            throw new IllegalArgumentException("Digite apenas uma letra!");
        }

        char letra = limpa.charAt(0);
        if (!Character.isLetter(letra)) {
            throw new IllegalArgumentException("Digite um caractere válido!");
        }
        return letra;
    }

    private void indexarPosicoes() {
        posicoes.clear();
        for (int i = 0; i < palavraSecreta.length(); i++) {
            char letra = palavraSecreta.charAt(i);
            if (!posicoes.containsKey(letra)) {
                posicoes.put(letra, new ArrayList<>());
            }
            posicoes.get(letra).add(i);
        }
    }

    // Getters para o Controller ler o estado atual do jogo

    /** A palavra com as letras descobertas e '_' nas demais, ex.: "_A_A_A". */
    public String getProgresso() {
        return String.valueOf(progresso);
    }

    public int getTentativas() {
        return tentativas;
    }

    /** Letras já tentadas, na ordem em que foram digitadas. Somente leitura. */
    public Set<Character> getLetrasTentadas() {
        return Collections.unmodifiableSet(letrasTentadas);
    }

    public String getPalavraSecreta() {
        return palavraSecreta;
    }

    public boolean isVitoria() {
        return getProgresso().equals(palavraSecreta);
    }

    public boolean isDerrota() {
        return tentativas <= 0;
    }
}
