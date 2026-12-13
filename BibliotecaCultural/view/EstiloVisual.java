package view;

import java.util.Locale;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.Interpolator;
import javafx.beans.value.ChangeListener;
import javafx.stage.Window;
import view.animacao.GerenciadorMovimento;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;
import view.tema.GerenciadorTema;
import view.tema.TemaVisual;

public class EstiloVisual {

    public static TemaVisual tema() {
        return GerenciadorTema.getTemaAtual();
    }

    public static String menu() {
        return tema().getMenu();
    }

    public static String fundo() {
        return tema().getFundo();
    }

    public static String painel() {
        return tema().getPainel();
    }

    public static String destaque() {
        return tema().getDestaque();
    }

    public static String texto() {
        return tema().getTexto();
    }

    public static String secundario() {
        return tema().getSecundario();
    }

    public static String dourado() {
        return "#B18A59";
    }

    public static String perigo() {
        return tema().isClaro() ? "#F3D2CC" : "#563C3B";
    }

    public static String textoPrincipal() {
        return tema().isClaro() ? texto() : menu();
    }

    public static String transparente(String cor, double opacidade) {
        Color valor = Color.web(cor);

        int vermelho = (int) Math.round(valor.getRed() * 255);
        int verde = (int) Math.round(valor.getGreen() * 255);
        int azul = (int) Math.round(valor.getBlue() * 255);

        return String.format(Locale.ROOT, "rgba(%d,%d,%d,%.3f)", vermelho, verde, azul, opacidade);
    }

    public static String fundo(String cor) {
        return "-fx-background-color: " + cor + ";";
    }

    public static String superficie() {
        return "-fx-background-color: " + transparente(painel(), 0.82) + ";" + "-fx-background-radius: 16; -fx-border-radius: 16;" + "-fx-border-color: " + transparente(destaque(), 0.23) + ";";
    }

    public static String fundoGradiente() {
        String inicio = tema() == TemaVisual.FOREST_ACRYLIC ? "#20301F" : painel();
    
        return "-fx-background-color: linear-gradient(to bottom right, "+ inicio + ", " + fundo() + " 65%, " + menu() + ");" + controles();
    }

    public static Label titulo(String conteudo) {
        Label label = new Label(conteudo);

        label.setStyle("-fx-font-family: Georgia; -fx-font-size: 30px;" + "-fx-font-weight: bold; -fx-text-fill: " + texto() + ";");

        label.setWrapText(true);

        return label;
    }

    public static Label texto(String conteudo) {
        Label label = new Label(conteudo);

        label.setStyle("-fx-font-family: 'System'; -fx-font-size: 14px;" + "-fx-text-fill: " + secundario() + ";");

        label.setWrapText(true);

        return label;
    }

    public static Button botao(String conteudo) {
        Button botao = new Button(conteudo);

        aplicarBotao(botao, false);
        microinteracao(botao);

        return botao;
    }

    public static Button botaoPrincipal(String conteudo) {
        Button botao = new Button(conteudo);

        aplicarBotao(botao, true);
        microinteracao(botao);

        return botao;
    }

    public static void aplicarBotao(Button botao, boolean principal) {
        String corFundo = principal ? destaque() : transparente(painel(), 0.84);
        String corTexto = principal ? textoPrincipal() : texto();

        botao.setStyle("-fx-background-color: " + corFundo + ";" + "-fx-text-fill: " + corTexto + ";" + "-fx-background-radius: 10; -fx-border-radius: 10;" + "-fx-border-color: " + transparente(destaque(), 0.18) + ";" + "-fx-padding: 11px 16px; -fx-font-size: 14px;" + "-fx-font-weight: " + (principal ? "bold" : "normal") + "; -fx-cursor: hand;");
    }

    public static void microinteracao(Button botao) {
        if (!GerenciadorMovimento.isAtivo()) {
    
            return;
        }
        ScaleTransition escala = new ScaleTransition(Duration.millis(125), botao);

        Runnable atualizar = () -> {
            escala.stop();

            double alvo = botao.isDisabled() ? 1.0 : botao.isPressed() ? 0.98 : botao.isHover() ? 1.025 : 1.0;

            escala.setToX(alvo);
            escala.setToY(alvo);
            escala.playFromStart();
        };

        botao.hoverProperty().addListener((obs, anterior, atual) -> atualizar.run());
        botao.pressedProperty().addListener((obs, anterior, atual) -> atualizar.run());
        botao.disabledProperty().addListener((obs, anterior, atual) -> atualizar.run());
    }   

    public static void revelar(Node pagina) {
        if (!GerenciadorMovimento.isAtivo()) {
            pagina.setOpacity(1);
            pagina.setTranslateY(0);
            
            return;
        }

        pagina.setOpacity(0.35);
        pagina.setTranslateY(8);

        FadeTransition fade = new FadeTransition(Duration.millis(240), pagina);
        fade.setToValue(1.0);

        TranslateTransition entrada = new TranslateTransition(Duration.millis(240), pagina);
        entrada.setToY(0);
        entrada.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition transicao = new ParallelTransition(fade, entrada);
        transicao.play();
    }

    public static HBox marca() {
        Group simbolo = new Group();

        double[][] coordenadas = {{3, 3, 3, 27}, {11, 8, 11, 27}, {19, 4, 19, 27}, {26, 5, 34, 27}};

        for (double[] c : coordenadas) {
            Line linha = new Line(c[0], c[1], c[2], c[3]);

            linha.setStroke(Color.web(destaque()));
            linha.setStrokeWidth(3.4);
            linha.setStrokeLineCap(StrokeLineCap.ROUND);

            simbolo.getChildren().add(linha);
        }

        Label nome = titulo("THEORIA");

        nome.setStyle("-fx-font-family: Georgia; -fx-font-size: 21px;" + "-fx-font-weight: bold; -fx-text-fill: " + texto() + ";");

        HBox marca = new HBox(10, simbolo, nome);
        marca.setAlignment(Pos.CENTER_LEFT);

        return marca;
    }
    
    public static StackPane ambiente(Node conteudo) {
        return ambiente(conteudo, null);
    }

        public static StackPane ambiente(Node conteudo, Window janela) {
        Pane fundo = new Pane();

        fundo.setMouseTransparent(true);
        fundo.setManaged(false);

        StackPane pilha = new StackPane(fundo, conteudo);

        fundo.prefWidthProperty().bind(pilha.widthProperty());
        fundo.prefHeightProperty().bind(pilha.heightProperty());

        pilha.widthProperty().addListener((obs, anterior, atual) -> fundo.resize(pilha.getWidth(), pilha.getHeight()));
        pilha.heightProperty().addListener((obs, anterior, atual) -> fundo.resize(pilha.getWidth(), pilha.getHeight()));

        String corCentral = tema() == TemaVisual.FOREST_ACRYLIC ? dourado() : secundario();

        Circle c1 = new Circle(190, Color.web(destaque(), 0.075));
        c1.centerXProperty().bind(pilha.widthProperty().multiply(0.87));
        c1.centerYProperty().bind(pilha.heightProperty().multiply(0.20));

        Circle c2 = new Circle(155, Color.web(corCentral, 0.085));
        c2.centerXProperty().bind(pilha.widthProperty().multiply(0.58));
        c2.centerYProperty().bind(pilha.heightProperty().multiply(0.92));

        Circle c3 = new Circle(105, Color.web(destaque(), 0.045));
        c3.centerXProperty().bind(pilha.widthProperty().multiply(0.98));
        c3.centerYProperty().bind(pilha.heightProperty().multiply(0.67));

        fundo.getChildren().addAll(c1, c2, c3);
        if (janela != null && GerenciadorMovimento.isAtivo()) {
            animarBolas(pilha, janela, c1, c2, c3);
        }

        Rectangle recorte = new Rectangle();

        recorte.widthProperty().bind(pilha.widthProperty());
        recorte.heightProperty().bind(pilha.heightProperty());

        fundo.setClip(recorte);
        pilha.setStyle(fundoGradiente());

        return pilha;
    }

    public static String selecao() {
        if (tema() == TemaVisual.FOREST_ACRYLIC) {
           return "#405A43";
        }
    
        Color cor = Color.web(painel()).interpolate(Color.web(destaque()), 0.23);

        return String.format(Locale.ROOT, "#%02X%02X%02X",
        Math.round(cor.getRed() * 255), Math.round(cor.getGreen() * 255), Math.round(cor.getBlue() * 255));
    }

    public static String sucesso() {
        return tema().isClaro() ? "#35633E" : destaque();
    }

    public static String aviso() {
        return tema().isClaro() ? "#805B24" : "#D9B477";
    }

    public static String erroTexto() {
        return tema().isClaro() ? "#973D38" : "#D6A291";
    }

    public static String controles() {
        return "-fx-base: " + painel() + ";" + "-fx-control-inner-background: " + painel() + ";"  + "-fx-control-inner-background-alt: " + fundo() + ";" + "-fx-text-base-color: " + texto() + ";" + "-fx-text-background-color: " + texto() + ";" + "-fx-text-inner-color: " + texto() + ";" + "-fx-accent: " + selecao() + ";" + "-fx-selection-bar: " + selecao() + ";" + "-fx-selection-bar-text: " + texto() + ";" + "-fx-focus-color: " + destaque() + ";" + "-fx-faint-focus-color: transparent;";
    }

    public static String campoPesquisa(String corFundo, int padding) {
        return fundo(corFundo) + "-fx-text-fill: " + texto() + ";" + "-fx-prompt-text-fill: " + secundario() + ";" + "-fx-background-radius: 8; -fx-padding: " + padding + "px;" + "-fx-focus-color: " + destaque() + ";";
    }

    public static String estiloLista() {
        return controles() + "-fx-background-radius: 8;";

    }
    
    private static void animarBolas(StackPane pilha, Window janela, Circle c1, Circle c2, Circle c3) {
        TranslateTransition a1 = criarFlutuacao(c1, 18, 14, 8);
        TranslateTransition a2 = criarFlutuacao(c2, -16, -20, 11);
        TranslateTransition a3 = criarFlutuacao(c3, -12, 10, 9);
    
        TranslateTransition[] animacoes = {a1, a2, a3};
    
        Runnable atualizar = () -> {
            for (TranslateTransition animacao : animacoes) {         
                if (janela.isShowing() && pilha.getScene() != null && GerenciadorMovimento.isAtivo()) {
                    if (animacao.getStatus() != Animation.Status.RUNNING) {
                        animacao.playFromStart();      
                    }
                } else {
                    animacao.stop();
                    animacao.getNode().setTranslateX(0); 
                    animacao.getNode().setTranslateY(0);
                }
            }
        };

        ChangeListener<Boolean> visibilidade = (obs, anterior, atual) -> atualizar.run();
    
        pilha.sceneProperty().addListener((obs, anterior, atual) -> {
            janela.showingProperty().removeListener(visibilidade);

            if (atual != null) {
                janela.showingProperty().addListener(visibilidade);
            }

            atualizar.run(); 
        });
    }

    private static TranslateTransition criarFlutuacao(Node elemento, double x, double y, double segundos) {
        TranslateTransition movimento = new TranslateTransition(Duration.seconds(segundos), elemento);
    
        movimento.setFromX(0);
        movimento.setFromY(0);
        movimento.setToX(x);
        movimento.setToY(y);
        movimento.setAutoReverse(true);
        movimento.setCycleCount(Animation.INDEFINITE);
        movimento.setInterpolator(Interpolator.EASE_BOTH);
    
        return movimento;
    }

    public static void elevarCard(Node card) {
        if (!GerenciadorMovimento.isAtivo()) {
            return;
        }

        TranslateTransition movimento = new TranslateTransition(Duration.millis(180), card);
        movimento.setInterpolator(Interpolator.EASE_BOTH);

        card.hoverProperty().addListener((obs, anterior, atual) -> {
            movimento.stop();
            movimento.setToY(atual ? -4 : 0);
            movimento.playFromStart();
        });

        card.sceneProperty().addListener((obs, anterior, atual) -> {
            if (atual == null) {  
                movimento.stop();
                card.setTranslateY(0);
            }
        });
    }
}
