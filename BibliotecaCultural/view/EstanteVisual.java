
package view;

import java.util.List;
import java.util.Locale;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.Priority;

public class EstanteVisual extends VBox {

    private final List<ItemAcervo> materiais;
    private final TilePane grade = new TilePane();

    private final TextField pesquisa = new TextField();

    private final ComboBox<String> categorias =
        new ComboBox<>();

    private final Label contador =
        EstiloVisual.texto("");

    public EstanteVisual(List<ItemAcervo> materiais) {

        this.materiais = materiais;

        setSpacing(16);

        pesquisa.setPromptText("Pesquisar título ou autor...");

        pesquisa.setStyle(
            "-fx-background-color: #141C18;" +
            "-fx-text-fill: #E8E9DC;" +
            "-fx-prompt-text-fill: #A3B3A0;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10px;"
        );

        HBox.setHgrow(pesquisa, Priority.ALWAYS);

        categorias.getItems().addAll(
            "Todos", "Livro", "Mangá", "HQ"
        );

        categorias.setValue("Todos");

        HBox filtros = new HBox(
            12, pesquisa, categorias
        );

        grade.setHgap(16);
        grade.setVgap(16);
        grade.setPadding(new Insets(8));

        ScrollPane rolagem = new ScrollPane(grade);

        rolagem.setFitToWidth(true);

        rolagem.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background: transparent;"
        );

        VBox.setVgrow(rolagem, Priority.ALWAYS);

        pesquisa.textProperty().addListener(
            (obs, anterior, atual) -> atualizar()
        );

        categorias.setOnAction(e -> atualizar());

        getChildren().addAll(
            filtros,
            contador,
            rolagem
        );

        atualizar();
    }

    private String obterCategoria(ItemAcervo item) {

        if (item instanceof Livro) {
            return "Livro";
        }

        if (item instanceof MangaHQs) {
            return ((MangaHQs) item).getTipo();
        }

        return "Outro";
    }

    private void atualizar() {

        grade.getChildren().clear();

        String termo = pesquisa.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

        String categoria = categorias.getValue();

        int quantidade = 0;

        for (ItemAcervo item : materiais) {

            boolean correspondePesquisa =
                item.getTitulo()
                    .toLowerCase(Locale.ROOT)
                    .contains(termo)
                ||
                item.getAutor()
                    .toLowerCase(Locale.ROOT)
                    .contains(termo);

            boolean correspondeCategoria =
                "Todos".equals(categoria)
                ||
                obterCategoria(item).equals(categoria);

            if (correspondePesquisa
                    && correspondeCategoria) {

                grade.getChildren().add(
                    new CardMaterial(item)
                );

                quantidade++;
            }
        }

        contador.setText(
            quantidade + " de " +
            materiais.size() + " materiais"
        );

        if (quantidade == 0) {
            grade.getChildren().add(
                EstiloVisual.texto(
                    "Nenhum material encontrado."
                )
            );
        }
    }
}
