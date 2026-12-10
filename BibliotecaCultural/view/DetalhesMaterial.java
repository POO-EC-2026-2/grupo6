
package view;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;
import javafx.scene.control.ScrollPane;
import javafx.geometry.Insets;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class DetalhesMaterial extends Dialog<Void> {
    private final EditorCapa editorCapa;
    public DetalhesMaterial(ItemAcervo material) {

        editorCapa = new EditorCapa(material);

        setTitle("Theoria - Detalhes");
        setHeaderText(null);
        setResizable(true);

        getDialogPane()
            .getButtonTypes()
            .add(ButtonType.CLOSE);

        getDialogPane().setPrefWidth(520);

        getDialogPane().setStyle(
            EstiloVisual.fundoGradiente() +
            "-fx-base: #202C24;" +
            "-fx-text-background-color: #E8E9DC;"
        );

        VBox conteudo = new VBox(14);
        conteudo.setPadding(new Insets(20));

        String categoria =
            CardMaterial.obterCategoria(material);

        conteudo.getChildren().addAll(

            EstiloVisual.texto(
                "THEORIA / DETALHES DO MATERIAL"
            ),

            EstiloVisual.titulo(
                material.getTitulo()
            ),

            EstiloVisual.texto(
                material.getAutor()
            ),

            criarLinha(
                "Categoria",
                categoria
            ),

            criarLinha(
                "ID",
                String.valueOf(material.getId())
            ),

            criarLinha(
                "Ano de publicação",
                String.valueOf(
                    material.getAnoPublicacao()
                )
            ),

            criarLinha(
                "Disponibilidade",
                material.isDisponivel()
                    ? "Disponível"
                    : "Indisponível"
            )
        );

        if (material instanceof Livro) {

            Livro livro = (Livro) material;

            conteudo.getChildren().addAll(

                criarLinha(
                    "ISBN",
                    livro.getIsbn()
                ),

                criarLinha(
                    "Número de páginas",
                    String.valueOf(
                        livro.getNumeroPaginas()
                    )
                )
            );

        } else if (material instanceof MangaHQs) {

            MangaHQs manga =
                (MangaHQs) material;

            conteudo.getChildren().addAll(

                criarLinha(
                    "Editora",
                    manga.getEditora()
                ),

                criarLinha(
                    "Volume",
                    String.valueOf(
                        manga.getVolume()
                    )
                )
            );
        }

        VBox prazo = new VBox(8);

        prazo.setPadding(new Insets(16));
        prazo.setStyle(
            EstiloVisual.superficie()
        );

        prazo.getChildren().addAll(

            EstiloVisual.texto(
                "PRAZO PREVISTO DE EMPRÉSTIMO"
            ),

            EstiloVisual.titulo(
                material.calcularPrazoDevolucao()
                + " dias"
            )
        );

        conteudo.getChildren().addAll(
        editorCapa,prazo
        );

        ScrollPane rolagem = new ScrollPane(conteudo);
        rolagem.setFitToWidth(true);
        rolagem.setPrefViewportHeight(480);

        rolagem.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-background: transparent;"
        );

        getDialogPane().setContent(rolagem);
    }

    private HBox criarLinha(
            String campo, String valor) {

        Label nome =
            EstiloVisual.texto(campo + ":");

        nome.setMinWidth(140);

        Label informacao =
            EstiloVisual.texto(valor);

        informacao.setWrapText(true);

        informacao.setStyle(
            "-fx-text-fill: #E8E9DC;" +
            "-fx-font-size: 14px;"
        );

        return new HBox(
            12,
            nome,
            informacao
        );
    }
    
    public boolean isCapaAlterada() {
            return editorCapa.isAlterado();

        }
}
