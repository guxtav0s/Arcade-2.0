package arcade.models;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Model do jogo Letroso.
 *
 * Esta classe guarda o estado da partida e implementa as regras. Ela não importa
 * classes do JavaFX: por isso, a lógica pode ser testada sem abrir uma janela.
 */
public class JogoLetroso {

    public static final int TAMANHO_MINIMO = 2;
    public static final int TAMANHO_MAXIMO = 10;
    private static final String ARQUIVO_PALAVRAS = "/data/letroso-palavras.txt";

    /** List: mantém o conjunto de palavras válidas carregado do arquivo. */
    private final List<String> palavras;

    /** Set: permite consultar rapidamente se um palpite existe no dicionário. */
    private final Set<String> dicionario;

    /** Queue: cada palavra secreta sai uma vez antes de a fila ser abastecida novamente. */
    private final Queue<String> filaPalavras = new ArrayDeque<>();

    /** List: registra as tentativas na ordem em que foram feitas. */
    private final List<Tentativa> historico = new ArrayList<>();

    /** Set: impede repetir palpites e conserva a ordem das tentativas. */
    private final Set<String> palpitesFeitos = new LinkedHashSet<>();

    private final boolean embaralharPalavras;
    private String palavraSecreta;
    private boolean partidaEncerrada;

    /** Cria o jogo usando o arquivo de palavras da aplicação. */
    public JogoLetroso() {
        this(carregarPalavras(), true);
    }

    /**
     * Construtor útil para testes: recebe palavras e mantém a ordem fornecida.
     * A primeira palavra da coleção será a primeira palavra secreta.
     */
    public JogoLetroso(Collection<String> palavrasDisponiveis) {
        this(palavrasDisponiveis, false);
    }

    private JogoLetroso(Collection<String> palavrasDisponiveis, boolean embaralhar) {
        if (palavrasDisponiveis == null) {
            throw new IllegalArgumentException("A lista de palavras não pode ser nula.");
        }

        // Set elimina duplicatas. LinkedHashSet mantém a ordem de leitura do arquivo.
        Set<String> palavrasUnicas = new LinkedHashSet<>();
        for (String palavra : palavrasDisponiveis) {
            if (palavra == null || palavra.trim().isEmpty()) {
                continue;
            }

            String normalizada = normalizar(palavra);
            if (ehPalavraValida(normalizada)) {
                palavrasUnicas.add(normalizada);
            }
        }

        // A List permite manter e percorrer a coleção em ordem.
        this.palavras = new ArrayList<>(palavrasUnicas);
        this.dicionario = new HashSet<>(this.palavras);
        this.embaralharPalavras = embaralhar;

        if (this.palavras.isEmpty()) {
            throw new IllegalStateException("O banco de palavras está vazio ou não possui palavras de 2 a 10 letras.");
        }

        iniciarNovoJogo();
    }

    /** Começa outra partida e limpa o histórico e os palpites anteriores. */
    public void iniciarNovoJogo() {
        if (filaPalavras.isEmpty()) {
            reabastecerFila();
        }

        // poll() retira a primeira palavra da fila (ordem FIFO).
        palavraSecreta = filaPalavras.poll();
        historico.clear();
        palpitesFeitos.clear();
        partidaEncerrada = false;
    }

    /**
     * Recebe uma palavra, valida e calcula as pistas de cada letra.
     *
     * @throws IllegalArgumentException quando a entrada é inválida ou repetida
     * @throws IllegalStateException quando a partida já foi vencida
     */
    public Tentativa tentarPalavra(String entrada) {
        if (partidaEncerrada) {
            throw new IllegalStateException("Você já descobriu a palavra. Comece um novo jogo!");
        }

        String palpite = normalizar(entrada);
        validarPalpite(palpite);

        // add() devolve false quando o palpite já estava no Set.
        if (!palpitesFeitos.add(palpite)) {
            throw new IllegalArgumentException("Você já tentou essa palavra!");
        }

        Tentativa tentativa = calcularPistas(palpite);
        historico.add(tentativa);

        if (tentativa.isAcertou()) {
            partidaEncerrada = true;
        }

        return tentativa;
    }

    private void validarPalpite(String palpite) {
        if (palpite == null || palpite.isEmpty()) {
            throw new IllegalArgumentException("Digite uma palavra antes de tentar.");
        }
        if (palpite.length() < TAMANHO_MINIMO || palpite.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("A palavra precisa ter de 2 a 10 letras.");
        }
        if (!ehPalavraValida(palpite)) {
            throw new IllegalArgumentException("Digite somente letras, sem espaços ou números.");
        }
        if (!dicionario.contains(palpite)) {
            throw new IllegalArgumentException("Essa palavra não está no dicionário desta versão. Tente outra da lista.");
        }
    }

    /**
     * Calcula uma maior subsequência comum entre o palpite e a palavra secreta.
     * As letras dessa subsequência ficam verdes porque preservam a ordem.
     * As outras letras que ainda existem na palavra ficam amarelas.
     */
    private Tentativa calcularPistas(String palpite) {
        int[] posicoesSecretas = encontrarSubsequencia(palpite, palavraSecreta);
        EstadoLetra[] estados = new EstadoLetra[palpite.length()];

        // Map: letra -> quantidade de vezes que ainda existe na palavra secreta.
        Map<Character, Integer> quantidadesRestantes = contarLetras(palavraSecreta);

        // Primeiro reservamos as ocorrências que ficaram verdes.
        for (int i = 0; i < palpite.length(); i++) {
            if (posicoesSecretas[i] >= 0) {
                estados[i] = EstadoLetra.VERDE;
                consumirLetra(quantidadesRestantes, palpite.charAt(i));
            }
        }

        // Depois, as letras restantes são amarelas; as demais são cinzas.
        for (int i = 0; i < palpite.length(); i++) {
            if (estados[i] != null) {
                continue;
            }

            char letra = palpite.charAt(i);
            int quantidade = quantidadesRestantes.getOrDefault(letra, 0);
            if (quantidade > 0) {
                estados[i] = EstadoLetra.AMARELO;
                quantidadesRestantes.put(letra, quantidade - 1);
            } else {
                estados[i] = EstadoLetra.CINZA;
            }
        }

        List<Casa> casas = new ArrayList<>();
        for (int i = 0; i < palpite.length(); i++) {
            int posicaoSecreta = posicoesSecretas[i];
            boolean verde = estados[i] == EstadoLetra.VERDE;
            boolean inicio = verde && posicaoSecreta == 0;
            boolean fim = verde && posicaoSecreta == palavraSecreta.length() - 1;

            // Duas casas ficam ligadas quando as letras verdes são vizinhas na resposta.
            boolean ligadaAProxima = false;
            if (verde && i < palpite.length() - 1 && posicoesSecretas[i + 1] >= 0) {
                ligadaAProxima = posicoesSecretas[i + 1] == posicaoSecreta + 1;
            }

            casas.add(new Casa(palpite.charAt(i), estados[i], inicio, fim, ligadaAProxima));
        }

        return new Tentativa(palpite, casas, palpite.equals(palavraSecreta));
    }

    /**
     * Retorna, para cada posição do palpite, a posição correspondente na palavra
     * secreta. -1 significa que a letra não faz parte da subsequência verde.
     * A tabela dinâmica encontra uma maior subsequência comum (LCS).
     */
    private int[] encontrarSubsequencia(String palpite, String segredo) {
        int linhas = palpite.length();
        int colunas = segredo.length();
        int[][] tabela = new int[linhas + 1][colunas + 1];

        for (int i = linhas - 1; i >= 0; i--) {
            for (int j = colunas - 1; j >= 0; j--) {
                if (palpite.charAt(i) == segredo.charAt(j)) {
                    tabela[i][j] = 1 + tabela[i + 1][j + 1];
                } else {
                    tabela[i][j] = Math.max(tabela[i + 1][j], tabela[i][j + 1]);
                }
            }
        }

        int[] correspondencias = new int[linhas];
        Arrays.fill(correspondencias, -1);

        int i = 0;
        int j = 0;
        while (i < linhas && j < colunas) {
            if (palpite.charAt(i) == segredo.charAt(j)) {
                correspondencias[i] = j;
                i++;
                j++;
            } else if (tabela[i + 1][j] >= tabela[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }

        return correspondencias;
    }

    private Map<Character, Integer> contarLetras(String palavra) {
        Map<Character, Integer> quantidades = new HashMap<>();
        for (char letra : palavra.toCharArray()) {
            int atual = quantidades.getOrDefault(letra, 0);
            quantidades.put(letra, atual + 1);
        }
        return quantidades;
    }

    private void consumirLetra(Map<Character, Integer> quantidades, char letra) {
        int atual = quantidades.getOrDefault(letra, 0);
        quantidades.put(letra, atual - 1);
    }

    private void reabastecerFila() {
        List<String> embaralhadas = new ArrayList<>(palavras);
        if (embaralharPalavras) {
            Collections.shuffle(embaralhadas);
        }

        // offer() coloca cada palavra no fim da fila.
        for (String palavra : embaralhadas) {
            filaPalavras.offer(palavra);
        }
    }

    private static List<String> carregarPalavras() {
        List<String> lista = new ArrayList<>();
        InputStream entrada = JogoLetroso.class.getResourceAsStream(ARQUIVO_PALAVRAS);

        if (entrada == null) {
            throw new IllegalStateException("Não foi possível encontrar o arquivo " + ARQUIVO_PALAVRAS);
        }

        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    lista.add(linha.trim());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler o banco de palavras do Letroso.", e);
        }

        return lista;
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return null;
        }

        String maiusculo = texto.trim().toUpperCase(Locale.ROOT);
        return Normalizer.normalize(maiusculo, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    private static boolean ehPalavraValida(String palavra) {
        if (palavra == null || palavra.length() < TAMANHO_MINIMO || palavra.length() > TAMANHO_MAXIMO) {
            return false;
        }
        for (int i = 0; i < palavra.length(); i++) {
            if (!Character.isLetter(palavra.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public String getPalavraSecreta() {
        return palavraSecreta;
    }

    public int getQuantidadeTentativas() {
        return historico.size();
    }

    public List<Tentativa> getHistorico() {
        return Collections.unmodifiableList(historico);
    }

    public Set<String> getPalpitesFeitos() {
        return Collections.unmodifiableSet(palpitesFeitos);
    }

    public boolean isPartidaEncerrada() {
        return partidaEncerrada;
    }

    public enum EstadoLetra {
        VERDE,
        AMARELO,
        CINZA
    }

    /** Resultado visual de uma única letra do palpite. */
    public static class Casa {
        private final char letra;
        private final EstadoLetra estado;
        private final boolean inicioPalavra;
        private final boolean fimPalavra;
        private final boolean ligadaAProxima;

        public Casa(char letra, EstadoLetra estado, boolean inicioPalavra,
                    boolean fimPalavra, boolean ligadaAProxima) {
            this.letra = letra;
            this.estado = estado;
            this.inicioPalavra = inicioPalavra;
            this.fimPalavra = fimPalavra;
            this.ligadaAProxima = ligadaAProxima;
        }

        public char getLetra() {
            return letra;
        }

        public EstadoLetra getEstado() {
            return estado;
        }

        public boolean isInicioPalavra() {
            return inicioPalavra;
        }

        public boolean isFimPalavra() {
            return fimPalavra;
        }

        public boolean isLigadaAProxima() {
            return ligadaAProxima;
        }
    }

    /** Resultado completo de um palpite. */
    public static class Tentativa {
        private final String palavra;
        private final List<Casa> casas;
        private final boolean acertou;

        public Tentativa(String palavra, List<Casa> casas, boolean acertou) {
            this.palavra = palavra;
            this.casas = Collections.unmodifiableList(new ArrayList<>(casas));
            this.acertou = acertou;
        }

        public String getPalavra() {
            return palavra;
        }

        public List<Casa> getCasas() {
            return casas;
        }

        public boolean isAcertou() {
            return acertou;
        }
    }
}
