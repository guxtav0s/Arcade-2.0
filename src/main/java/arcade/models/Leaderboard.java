package arcade.models;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Model do Leaderboard retrô: persiste pontuações do Tetris e tempos (em segundos)
 * dos demais jogos em um arquivo .txt na pasta do projeto.
 */
public class Leaderboard {

    public static final Path ARQUIVO_PADRAO = Path.of("leaderboard.txt");
    private static final int LIMITE_POR_JOGO = 10;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static String jogadorAtual = "ARC";

    public enum Jogo {
        TETRIS("TETRIS", "pts", true),
        FORCA("FORCA", "s", false),
        LETROSO("LETROSO", "s", false);

        private final String titulo;
        private final String unidade;
        private final boolean maiorMelhor;

        Jogo(String titulo, String unidade, boolean maiorMelhor) {
            this.titulo = titulo;
            this.unidade = unidade;
            this.maiorMelhor = maiorMelhor;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getUnidade() {
            return unidade;
        }

        public boolean isMaiorMelhor() {
            return maiorMelhor;
        }
    }

    public static final class Registro {
        private final Jogo jogo;
        private final String jogador;
        private final long valor;
        private final String dataHora;

        public Registro(Jogo jogo, String jogador, long valor, String dataHora) {
            this.jogo = jogo;
            this.jogador = jogador;
            this.valor = valor;
            this.dataHora = dataHora;
        }

        public Jogo getJogo() {
            return jogo;
        }

        public String getJogador() {
            return jogador;
        }

        public long getValor() {
            return valor;
        }

        public String getDataHora() {
            return dataHora;
        }

        public String getValorFormatado() {
            return valor + " " + jogo.getUnidade();
        }
    }

    private final Path arquivo;
    private final List<Registro> registros = new ArrayList<>();

    public Leaderboard() {
        this(ARQUIVO_PADRAO);
    }

    public Leaderboard(Path arquivo) {
        this.arquivo = arquivo;
        carregar();
    }

    public void registrar(Jogo jogo, String jogador, long valor) {
        if (jogo == null) {
            throw new IllegalArgumentException("O jogo não pode ser nulo.");
        }
        if (valor < 0) {
            throw new IllegalArgumentException("O valor do registro não pode ser negativo.");
        }
        String nomeLimpo = sanitizarJogador(jogador);
        String agora = LocalDateTime.now().format(FORMATO_DATA);
        registros.add(new Registro(jogo, nomeLimpo, valor, agora));
        salvar();
    }

    public List<Registro> listarPorJogo(Jogo jogo) {
        Comparator<Registro> comparador = jogo.isMaiorMelhor()
                ? Comparator.comparingLong(Registro::getValor).reversed()
                : Comparator.comparingLong(Registro::getValor);

        return registros.stream()
                .filter(r -> r.getJogo() == jogo)
                .sorted(comparador)
                .limit(LIMITE_POR_JOGO)
                .toList();
    }

    public void limpar() {
        registros.clear();
        salvar();
    }

    public Path getArquivo() {
        return arquivo;
    }

    public static String getJogadorAtual() {
        return jogadorAtual;
    }

    public static void setJogadorAtual(String nome) {
        jogadorAtual = sanitizarJogador(nome);
    }

    private void carregar() {
        registros.clear();
        if (!Files.exists(arquivo)) {
            return;
        }
        try {
            List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
            for (String linha : linhas) {
                String aparada = linha.trim();
                if (aparada.isEmpty() || aparada.startsWith("#")) {
                    continue;
                }
                Registro registro = parsearLinha(aparada);
                if (registro != null) {
                    registros.add(registro);
                }
            }
        } catch (IOException ignored) {
            // Se não for possível ler, inicia com lista vazia
        }
    }

    private void salvar() {
        try {
            Path pai = arquivo.getParent();
            if (pai != null) {
                Files.createDirectories(pai);
            }
            List<String> linhas = new ArrayList<>();
            linhas.add("# ARCADE JAVA - LEADERBOARD (JOGO;JOGADOR;VALOR;DATA)");
            for (Registro r : registros) {
                linhas.add(r.getJogo().name() + ";" + r.getJogador() + ";" + r.getValor() + ";" + r.getDataHora());
            }
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao salvar leaderboard em " + arquivo, e);
        }
    }

    private Registro parsearLinha(String linha) {
        String[] partes = linha.split(";");
        if (partes.length < 4) {
            return null;
        }
        try {
            Jogo jogo = Jogo.valueOf(partes[0].trim().toUpperCase());
            String jogador = sanitizarJogador(partes[1]);
            long valor = Long.parseLong(partes[2].trim());
            String dataHora = partes[3].trim();
            return new Registro(jogo, jogador, valor, dataHora);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String sanitizarJogador(String jogador) {
        if (jogador == null) {
            return "ARC";
        }
        String limpo = jogador.replace(";", "").replace("\n", "").replace("\r", "").trim().toUpperCase();
        if (limpo.isEmpty()) {
            return "ARC";
        }
        return limpo.length() > 12 ? limpo.substring(0, 12) : limpo;
    }
}
