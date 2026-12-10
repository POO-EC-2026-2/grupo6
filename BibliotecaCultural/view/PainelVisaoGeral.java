
package view;

import java.util.List;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;

public class PainelVisaoGeral extends VBox {

    public PainelVisaoGeral(
            List<ItemAcervo> itens,
            Runnable aoCadastrar) {

        setSpacing(18);

        int livros = 0;
        int mangas = 0;
        int hqs = 0;
        int disponiveis = 0;

        for (ItemAcervo item : itens) {

            if (item.isDisponivel()) {
                disponiveis++;
            }

            if (item instanceof Livro) {
                livros++;
            } else if (item instanceof MangaHQs) {

                MangaHQs material = (MangaHQs) item;

                if ("Mangá".equals(material.getTipo())) {
                    mangas++;
                } else if ("HQ".equals(material.getTipo())) {
                    hqs++;
                }
            }
        }

        HBox indicadores = new HBox(12,
            criarCartao("Total de materiais", itens.size()),
            criarCartao("Disponíveis", disponiveis),
            criarCartao("Indisponíveis",
                itens.size() - disponiveis)
        );

        HBox categorias = new HBox(12,
            criarCartao("Livros", livros),
            criarCartao("Mangás", mangas),
            criarCartao("HQs", hqs)
        );

        VBox painelGrafico = new VBox(12);
        painelGrafico.setPadding(new Insets(18));
        painelGrafico.setStyle(EstiloVisual.superficie());

        painelGrafico.getChildren().add(
            EstiloVisual.texto("COMPOSIÇÃO DO ACERVO")
        );

        if (itens.isEmpty()) {

            painelGrafico.getChildren().add(
                EstiloVisual.texto(
                    "Cadastre materiais para visualizar o gráfico."
                )
            );

        } else {

            PieChart grafico = new PieChart(
                FXCollections.observableArrayList(
                    new PieChart.Data("Livros", livros),
                    new PieChart.Data("Mangás", mangas),
                    new PieChart.Data("HQs", hqs)
                )
            );

            grafico.setAnimated(false);
            grafico.setLegendVisible(false);
            grafico.setLabelsVisible(false);
            grafico.setPrefHeight(200);

            String[] cores = {
                "#B9CAA7",
                "#B18A59",
                "#8195AD"
            };

            for (int i = 0; i < grafico.getData().size(); i++) {

                PieChart.Data dado = grafico.getData().get(i);
                String cor = cores[i];

                dado.nodeProperty().addListener(
                    (obs, anterior, atual) -> {

                        if (atual != null) {
                            atual.setStyle(
                                "-fx-pie-color: " + cor + ";"
                            );
                        }
                    }
                );

                if (dado.getNode() != null) {
                    dado.getNode().setStyle(
                        "-fx-pie-color: " + cor + ";"
                    );
                }
            }

            HBox legenda = new HBox(20,
                EstiloVisual.texto("● Livros: " + livros),
                EstiloVisual.texto("● Mangás: " + mangas),
                EstiloVisual.texto("● HQs: " + hqs)
            );

            painelGrafico.getChildren().addAll(
                grafico,
                legenda
            );
        }

        Button cadastrar =
            EstiloVisual.botaoPrincipal("+ Novo material");

        cadastrar.setOnAction(e -> aoCadastrar.run());

        getChildren().addAll(
            indicadores,
            categorias,
            painelGrafico,
            cadastrar
        );
    }

    private VBox criarCartao(String titulo, int valor) {

        VBox cartao = new VBox(8,
            EstiloVisual.texto(titulo),
            EstiloVisual.titulo(String.valueOf(valor))
        );

        cartao.setPadding(new Insets(16));
        cartao.setStyle(EstiloVisual.superficie());
        cartao.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(cartao, Priority.ALWAYS);

        return cartao;
    }
}
