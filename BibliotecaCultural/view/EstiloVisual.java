package view;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.Group;
import javafx.util.Duration;

/** Identidade visual Forest Acrylic; nenhuma regra de negocio. */
public class EstiloVisual {
    public static final String MENU = "#0C130F";
    public static final String FUNDO = "#141C18";
    public static final String PAINEL = "#202C24";
    public static final String DESTAQUE = "#B9CAA7";
    public static final String TEXTO = "#E8E9DC";
    public static final String SECUNDARIO = "#A3B3A0";
    public static final String DOURADO = "#B18A59";
    // Cor semantica reservada a erros, fora da paleta de identidade.
    public static final String PERIGO = "#563C3B";

    public static String fundo(String cor) {
        return "-fx-background-color: " + cor + ";";
    }

    public static String superficie() {
        return "-fx-background-color: rgba(32,44,36,0.82);" +
            "-fx-background-radius: 16; -fx-border-radius: 16;" +
            "-fx-border-color: rgba(185,202,167,0.23);";
    }

    public static String fundoGradiente() {
        return "-fx-background-color: linear-gradient(to bottom right, #20301f, #141C18 65%, #0C130F);";
    }

    public static Label titulo(String texto) {
        Label label = new Label(texto);
        label.setStyle("-fx-font-family: Georgia; -fx-font-size: 30px;" +
            "-fx-font-weight: bold; -fx-text-fill: " + TEXTO + ";");
        label.setWrapText(true);
        return label;
    }

    public static Label texto(String texto) {
        Label label = new Label(texto);
        label.setStyle("-fx-font-family: 'System'; -fx-font-size: 14px;" +
            "-fx-text-fill: " + SECUNDARIO + ";");
        label.setWrapText(true);
        return label;
    }

    public static Button botao(String texto) {
        Button b = new Button(texto);
        aplicarBotao(b, false);
        microinteracao(b);
        return b;
    }

    public static Button botaoPrincipal(String texto) {
        Button b = new Button(texto);
        aplicarBotao(b, true);
        microinteracao(b);
        return b;
    }

    public static void aplicarBotao(Button b, boolean principal) {
        b.setStyle("-fx-background-color: " + (principal ? DESTAQUE : "rgba(32,44,36,0.84)") + ";" +
            "-fx-text-fill: " + (principal ? MENU : TEXTO) + ";" +
            "-fx-background-radius: 10; -fx-border-radius: 10;" +
            "-fx-border-color: rgba(185,202,167,0.18);" +
            "-fx-padding: 11px 16px; -fx-font-size: 14px;" +
            "-fx-font-weight: " + (principal ? "bold" : "normal") + "; -fx-cursor: hand;");
    }

    public static void microinteracao(Button b) {
        ScaleTransition escala = new ScaleTransition(Duration.millis(125), b);
        Runnable atualizar = () -> {
            escala.stop();
            double alvo = b.isDisabled() ? 1.0 : b.isPressed() ? 0.98 : b.isHover() ? 1.025 : 1.0;
            escala.setToX(alvo); escala.setToY(alvo); escala.playFromStart();
        };
        b.hoverProperty().addListener((o, antes, depois) -> atualizar.run());
        b.pressedProperty().addListener((o, antes, depois) -> atualizar.run());
        b.disabledProperty().addListener((o, antes, depois) -> atualizar.run());
    }

    public static void revelar(Node pagina) {
        pagina.setOpacity(0.35);
        FadeTransition fade = new FadeTransition(Duration.millis(200), pagina);
        fade.setToValue(1.0); fade.play();
    }

    /** Quatro lombadas vetoriais, a ultima inclinada. */
    public static HBox marca() {
        Group simbolo = new Group();
        double[][] coords = {{3,3,3,27},{11,8,11,27},{19,4,19,27},{26,5,34,27}};
        for (double[] c : coords) {
            Line l = new Line(c[0],c[1],c[2],c[3]);
            l.setStroke(Color.web(DESTAQUE)); l.setStrokeWidth(3.4);
            l.setStrokeLineCap(StrokeLineCap.ROUND); simbolo.getChildren().add(l);
        }
        Label nome = titulo("THEORIA");
        nome.setStyle("-fx-font-family: Georgia; -fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + TEXTO + ";");
        HBox marca = new HBox(10, simbolo, nome);
        marca.setAlignment(Pos.CENTER_LEFT); return marca;
    }

    /** Formas de fundo; nao capturam cliques, nao se sobrepoem ao texto. */
    public static StackPane ambiente(Node conteudo) {
        Pane fundo = new Pane();
        fundo.setMouseTransparent(true);
        fundo.setManaged(false);
        StackPane pilha = new StackPane(fundo, conteudo);
        fundo.prefWidthProperty().bind(pilha.widthProperty());
        fundo.prefHeightProperty().bind(pilha.heightProperty());
        pilha.widthProperty().addListener((o,a,v) -> fundo.resize(pilha.getWidth(), pilha.getHeight()));
        pilha.heightProperty().addListener((o,a,v) -> fundo.resize(pilha.getWidth(), pilha.getHeight()));
        Circle c1 = new Circle(190, Color.web(DESTAQUE, 0.075));
        c1.centerXProperty().bind(pilha.widthProperty().multiply(0.87));
        c1.centerYProperty().bind(pilha.heightProperty().multiply(0.20));
        Circle c2 = new Circle(155, Color.web(DOURADO, 0.085));
        c2.centerXProperty().bind(pilha.widthProperty().multiply(0.58));
        c2.centerYProperty().bind(pilha.heightProperty().multiply(0.92));
        Circle c3 = new Circle(105, Color.web(DESTAQUE, 0.045));
        c3.centerXProperty().bind(pilha.widthProperty().multiply(0.98));
        c3.centerYProperty().bind(pilha.heightProperty().multiply(0.67));
        fundo.getChildren().addAll(c1,c2,c3);
        javafx.scene.shape.Rectangle recorte = new javafx.scene.shape.Rectangle();
        recorte.widthProperty().bind(pilha.widthProperty()); recorte.heightProperty().bind(pilha.heightProperty());
        fundo.setClip(recorte);
        pilha.setStyle(fundoGradiente());
        return pilha;
    }
}
