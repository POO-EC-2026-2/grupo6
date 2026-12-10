
package view;

import java.util.Locale;
import java.util.function.Consumer;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;

public class CardMaterial extends VBox {

    private final ItemAcervo material;

    public CardMaterial(
            ItemAcervo material,
            Consumer<ItemAcervo> aoSelecionar) {

        this.material = material;

        setSpacing(8);
        setPadding(new Insets(12));
        setPrefWidth(170);
        setMaxWidth(170);
        setAlignment(Pos.TOP_LEFT);
        setStyle(EstiloVisual.superficie());

        String categoria = obterCategoria(material);

        StackPane capa = new StackPane();
        capa.setPrefSize(146, 190);

        String cor = "#344D3B";

        if ("Mangá".equals(categoria)) {
            cor = "#65523D";
        } else if ("HQ".equals(categoria)) {
            cor = "#454C64";
        }

        capa.setStyle(
            "-fx-background-color: " + cor + ";" +
            "-fx-background-radius: 10;"
        );

        Label simbolo = new Label(
            material.getTitulo()
                .substring(0, 1)
                .toUpperCase(Locale.ROOT)
        );

        simbolo.setStyle(
            "-fx-font-family: Georgia;" +
            "-fx-font-size: 62px;" +
            "-fx-text-fill: #B9CAA7;"
        );

        capa.getChildren().add(simbolo);

        Label titulo =
            EstiloVisual.texto(material.getTitulo());

        titulo.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #E8E9DC;"
        );

        titulo.setWrapText(true);

        Label autor =
            EstiloVisual.texto(material.getAutor());

        Label tipo =
            EstiloVisual.texto(categoria);

        Label status = EstiloVisual.texto(
            material.isDisponivel()
                ? "Disponível"
                : "Indisponível"
        );

        status.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-text-fill: " +
            (material.isDisponivel()
                ? "#B9CAA7" : "#D6A291") + ";"
        );

        Button detalhes =
            EstiloVisual.botao("Ver detalhes");

        detalhes.setMaxWidth(Double.MAX_VALUE);

        detalhes.setOnAction(
            e -> aoSelecionar.accept(material)
        );

        getChildren().addAll(
            capa,
            titulo,
            autor,
            tipo,
            status,
            detalhes
        );
    }

    public static String obterCategoria(
            ItemAcervo item) {

        if (item instanceof Livro) {
            return "Livro";
        }

        if (item instanceof MangaHQs) {
            return ((MangaHQs) item).getTipo();
        }

        return "Outro";
    }

    public ItemAcervo getMaterial() {
        return material;
    }
}
