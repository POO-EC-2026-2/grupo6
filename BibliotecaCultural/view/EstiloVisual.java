
package view;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class EstiloVisual {

    // Paleta Forest
    public static final String MENU = "#0C130F";
    public static final String FUNDO = "#141C18";
    public static final String PAINEL = "#202C24";
    public static final String DESTAQUE = "#B9CAA7";
    public static final String TEXTO = "#E8E9DC";
    public static final String SECUNDARIO = "#A3B3A0";
    public static final String PERIGO = "#563C3B";

    public static String fundo(String cor) {
        return "-fx-background-color: " + cor + ";";
    }

    public static Label titulo(String texto) {
        Label label = new Label(texto);

        label.setStyle(
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXTO + ";"
        );

        return label;
    }

    public static Label texto(String texto) {
        Label label = new Label(texto);

        label.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + SECUNDARIO + ";"
        );

        label.setWrapText(true);

        return label;
    }

    public static Button botao(String texto) {
        Button botao = new Button(texto);

        botao.setStyle(
            "-fx-background-color: " + PAINEL + ";" +
            "-fx-text-fill: " + TEXTO + ";" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 12px 18px;" +
            "-fx-font-size: 14px;" +
            "-fx-cursor: hand;"
        );

        return botao;
    }

    public static Button botaoPrincipal(String texto) {
        Button botao = new Button(texto);

        botao.setStyle(
            "-fx-background-color: " + DESTAQUE + ";" +
            "-fx-text-fill: " + MENU + ";" +
            "-fx-background-radius: 7;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 12px 18px;" +
            "-fx-cursor: hand;"
        );

        return botao;
    }
}
