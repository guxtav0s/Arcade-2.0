package arcade.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Carrega uma tela com o FXMLLoader, vincula o CSS à Scene e mostra no Stage.
 * Concentra o que antes estava repetido em MenuController e ForcaController.
 */
public final class Navegador {

    private Navegador() {
    }

    /** Mostra a tela no Stage informado (usado pelo MainApp na abertura). */
    public static void mostrar(Stage stage, Tela tela) throws IOException {
        FXMLLoader loader = new FXMLLoader(recurso(tela.getFxml()));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(recurso(tela.getCss()).toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    /** Troca de tela a partir do evento de um componente que já está na Scene (ex.: o botão clicado). */
    public static void irPara(ActionEvent event, Tela tela) throws IOException {
        Node origem = (Node) event.getSource();
        Stage stage = (Stage) origem.getScene().getWindow();
        mostrar(stage, tela);
    }

    // getResource devolve null quando o caminho está errado; aqui o erro fica claro em vez de um NullPointerException
    private static URL recurso(String caminho) {
        URL url = Navegador.class.getResource(caminho);
        if (url == null) {
            throw new IllegalStateException("Recurso não encontrado no classpath: " + caminho);
        }
        return url;
    }
}
