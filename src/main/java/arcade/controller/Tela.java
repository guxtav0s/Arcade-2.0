package arcade.controller;

/** Cada tela é um par de arquivos: estrutura FXML + aparência CSS. */
public enum Tela {
    MENU("/fxml/menu-view.fxml", "/css/menu-style.css"),
    FORCA("/fxml/forca-view.fxml", "/css/forca-style.css"),
    LETROSO("/fxml/letroso-view.fxml", "/css/letroso-style.css"),
    TETRIS("/fxml/tetris-view.fxml", "/css/tetris-style.css"),
    LEADERBOARD("/fxml/leaderboard-view.fxml", "/css/leaderboard-style.css");

    private final String fxml;
    private final String css;

    Tela(String fxml, String css) {
        this.fxml = fxml;
        this.css = css;
    }

    public String getFxml() {
        return fxml;
    }

    public String getCss() {
        return css;
    }
}
