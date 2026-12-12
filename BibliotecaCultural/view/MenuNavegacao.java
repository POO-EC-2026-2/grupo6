package view;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MenuNavegacao extends VBox {
    private final Map<Pagina, Button> botoes = new EnumMap<>(Pagina.class);

    public MenuNavegacao(Consumer<Pagina> aoNavegar) {
        setSpacing(7);
        setPadding(new Insets(18));
        setPrefWidth(220);
        setStyle("-fx-background-color: " + EstiloVisual.transparente(EstiloVisual.menu(), 0.90) + ";"
            + "-fx-border-color: transparent " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.18) + " transparent transparent;");

        getChildren().addAll(EstiloVisual.marca(), EstiloVisual.texto("ΘΕΩΡΙΑ / ACERVO"));
        grupo("BIBLIOTECA", aoNavegar, Pagina.VISAO_GERAL, Pagina.ACERVO, Pagina.ESTANTE);
        grupo("ORGANIZAÇÃO", aoNavegar, Pagina.CADASTRO, Pagina.LEITORES, Pagina.EMPRESTIMOS,
            Pagina.RESERVAS, Pagina.HISTORICO);
        grupo("SISTEMA", aoNavegar, Pagina.CONFIGURACOES, Pagina.SOBRE);

        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);
        Label assinatura = EstiloVisual.texto("Grupo 6 · UFG");
        assinatura.setStyle("-fx-font-size: 11px; -fx-text-fill: " + EstiloVisual.secundario() + ";");
        Region folga = new Region();
        HBox.setHgrow(folga, Priority.ALWAYS);
        Button sair = EstiloVisual.botao("Sair");
        sair.setAccessibleText("Sair do Theoria");
        sair.setOnAction(e -> Platform.exit());
        sair.setStyle("-fx-background-color: " + EstiloVisual.perigo() + "; -fx-text-fill: "
            + EstiloVisual.texto() + "; -fx-background-radius: 7; -fx-padding: 6 12; -fx-cursor: hand;");
        HBox rodape = new HBox(6, assinatura, folga, sair);
        rodape.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(espaco, rodape);
    }

    private void grupo(String nome, Consumer<Pagina> aoNavegar, Pagina... paginas) {
        Label rotulo = EstiloVisual.texto(nome);
        rotulo.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + EstiloVisual.secundario() + ";");
        VBox.setMargin(rotulo, new Insets(8, 0, 0, 0));
        getChildren().add(rotulo);
        for (Pagina pagina : paginas) {
            Button botao = EstiloVisual.botao(pagina.getTitulo());
            botao.setMaxWidth(Double.MAX_VALUE);
            botao.setOnAction(e -> aoNavegar.accept(pagina));
            botoes.put(pagina, botao);
            getChildren().add(botao);
        }
    }

    public void selecionar(Pagina selecionada) {
        for (Map.Entry<Pagina, Button> entrada : botoes.entrySet()) {
            EstiloVisual.aplicarBotao(entrada.getValue(), entrada.getKey() == selecionada);
        }
    }
}
