
package view;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MenuNavegacao extends VBox {

    private final Map<Pagina, Button> botoes =
        new EnumMap<>(Pagina.class);

    public MenuNavegacao(
            Consumer<Pagina> aoNavegar) {

        setSpacing(12);
        setPadding(new Insets(24));
        setPrefWidth(220);

        setStyle(
            "-fx-background-color: rgba(12,19,15,0.90);" +
            "-fx-border-color: transparent " +
            "rgba(185,202,167,0.18) transparent transparent;"
        );

        getChildren().addAll(
            EstiloVisual.marca(),
            EstiloVisual.texto("ΘΕΩΡΙΑ / ACERVO"),
            EstiloVisual.texto("BIBLIOTECA")
        );

        for (Pagina pagina : Pagina.values()) {

            Button botao = EstiloVisual.botao(
                pagina.getTitulo()
            );

            botao.setMaxWidth(Double.MAX_VALUE);

            botao.setOnAction(
                e -> aoNavegar.accept(pagina)
            );

            botoes.put(pagina, botao);

            getChildren().add(botao);
        }

        Region espaco = new Region();

        VBox.setVgrow(
            espaco,
            Priority.ALWAYS
        );

        getChildren().addAll(
            espaco,
            EstiloVisual.texto(
                "Grupo 6 · UFG\nEtapa 2 · v0.2-dev"
            )
        );
    }

    public void selecionar(Pagina selecionada) {

        for (Map.Entry<Pagina, Button> entrada
                : botoes.entrySet()) {

            boolean ativo =
                entrada.getKey() == selecionada;

            EstiloVisual.aplicarBotao(
                entrada.getValue(),
                ativo
            );
        }
    }
}
