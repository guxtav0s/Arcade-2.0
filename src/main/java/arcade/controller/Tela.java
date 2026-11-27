package arcade.controller;

/**
 * As telas do Arcade. Cada uma é um par View (FXML) + estilo (CSS);
 * os caminhos espelham a pasta src/main/resources.
 */
public enum Tela {
    MENU("/fxml/menu-view.fxml", "/css/menu-style.css"),
    FORCA("/fxml/forca-view.fxml", "/css/forca-style.css");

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
