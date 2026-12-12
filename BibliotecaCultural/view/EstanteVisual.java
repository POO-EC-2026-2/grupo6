
package view;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import model.ItemAcervo;
import service.capas.CapaService;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.Priority;
import javafx.scene.image.Image;

public class EstanteVisual extends VBox {

    private final List<ItemAcervo> materiais;
    private final Consumer<ItemAcervo> aoSelecionar;

    private final TilePane grade = new TilePane();
    private final TextField pesquisa = new TextField();
    private final ComboBox<String> categorias = new ComboBox<>();
    private final ComboBox<String> disponibilidade = new ComboBox<>();
    private final ComboBox<String> ordenacao = new ComboBox<>();
    private final Label contador = EstiloVisual.texto("");

    public EstanteVisual(
            List<ItemAcervo> materiais,
            Consumer<ItemAcervo> aoSelecionar
    ) {
        this(materiais, aoSelecionar, null);
    }

    public EstanteVisual(
            List<ItemAcervo> materiais,
            Consumer<ItemAcervo> aoSelecionar,
            CapaService capaService
    ) {
        if (materiais == null || aoSelecionar == null) {
            throw new IllegalArgumentException(
                "Os materiais e a ação de seleção são obrigatórios."
            );
        }

        this.materiais = new ArrayList<>(materiais);
        this.aoSelecionar = aoSelecionar;

        carregarCapasPersistidas(capaService);

        setSpacing(16);

        pesquisa.setPromptText(
            "Pesquisar título, autor ou ID..."
        );

        pesquisa.setStyle(
            "-fx-background-color: #141C18;"
            + "-fx-text-fill: #E8E9DC;"
            + "-fx-prompt-text-fill: #A3B3A0;"
            + "-fx-background-radius: 8;"
            + "-fx-padding: 10px;"
        );

        HBox.setHgrow(pesquisa, Priority.ALWAYS);

        categorias.getItems().addAll(
            "Todos",
            "Livro",
            "Mangá",
            "HQ"
        );

        categorias.setValue("Todos");

        disponibilidade.getItems().addAll(
            "Todos",
            "Disponíveis",
            "Indisponíveis"
        );

        disponibilidade.setValue("Todos");

        ordenacao.getItems().addAll(
            "Título A-Z",
            "Título Z-A",
            "Mais recentes",
            "Mais antigos"
        );

        ordenacao.setValue("Título A-Z");

        configurarCombo(categorias);
        configurarCombo(disponibilidade);
        configurarCombo(ordenacao);

        Button limpar = EstiloVisual.botao("Limpar filtros");

        limpar.setOnAction(e -> {
            pesquisa.clear();
            categorias.setValue("Todos");
            disponibilidade.setValue("Todos");
            ordenacao.setValue("Título A-Z");

            atualizar();
        });

        HBox barraPesquisa = new HBox(
            12,
            pesquisa,
            limpar
        );

        HBox filtros = new HBox(
            12,
            categorias,
            disponibilidade,
            ordenacao
        );

        grade.setHgap(16);
        grade.setVgap(16);
        grade.setPadding(new Insets(8));

        ScrollPane rolagem = new ScrollPane(grade);

        rolagem.setFitToWidth(true);

        rolagem.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-background: transparent;"
        );

        VBox.setVgrow(rolagem, Priority.ALWAYS);

        pesquisa.textProperty().addListener(
            (obs, anterior, atual) -> atualizar()
        );

        categorias.setOnAction(e -> atualizar());
        disponibilidade.setOnAction(e -> atualizar());
        ordenacao.setOnAction(e -> atualizar());

        getChildren().addAll(
            barraPesquisa,
            filtros,
            contador,
            rolagem
        );

        atualizar();
    }

    private void carregarCapasPersistidas(CapaService capaService) {
        if (capaService == null) {
            return;
        }

        for (ItemAcervo material : materiais) {

            if (material == null
                    || material.getId() <= 0
                    || CapasSessao.possuiCapa(material.getId())) {
                continue;
            }

            try {
                Image imagem = capaService.carregar(
                    material.getId()
                );

                if (imagem != null) {
                    CapasSessao.definir(
                        material.getId(),
                        imagem
                    );
                }

            } catch (IOException | RuntimeException ex) {
                // A estante continua disponível mesmo se uma capa
                // estiver ausente ou não puder ser carregada.
            }
        }
    }

    private void configurarCombo(ComboBox<String> combo) {
        combo.setStyle(
            "-fx-base: #141C18;"
            + "-fx-text-base-color: #E8E9DC;"
            + "-fx-background-radius: 8;"
            + "-fx-font-size: 13px;"
        );
    }

    private void atualizar() {
        grade.getChildren().clear();

        String termo = pesquisa.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

        String categoria = categorias.getValue();
        String status = disponibilidade.getValue();

        List<ItemAcervo> resultados = new ArrayList<>();

        for (ItemAcervo item : materiais) {

            boolean correspondePesquisa =
                item.getTitulo().toLowerCase(Locale.ROOT).contains(termo)
                || item.getAutor().toLowerCase(Locale.ROOT).contains(termo)
                || String.valueOf(item.getId()).equals(termo);

            boolean correspondeCategoria =
                "Todos".equals(categoria)
                || CardMaterial.obterCategoria(item).equals(categoria);

            boolean correspondeStatus =
                "Todos".equals(status)
                || ("Disponíveis".equals(status) && item.isDisponivel())
                || ("Indisponíveis".equals(status) && !item.isDisponivel());

            if (correspondePesquisa
                    && correspondeCategoria
                    && correspondeStatus) {
                resultados.add(item);
            }
        }

        ordenar(resultados);

        for (ItemAcervo item : resultados) {
            grade.getChildren().add(
                new CardMaterial(item, aoSelecionar)
            );
        }

        contador.setText(
            resultados.size() + " de " + materiais.size() + " materiais"
        );

        if (resultados.isEmpty()) {
            grade.getChildren().add(
                EstiloVisual.texto("Nenhum material encontrado.")
            );
        }
    }

    private void ordenar(List<ItemAcervo> resultados) {
        Comparator<ItemAcervo> comparador =
            Comparator.comparing(
                ItemAcervo::getTitulo,
                String.CASE_INSENSITIVE_ORDER
            );

        switch (ordenacao.getValue()) {

            case "Título Z-A":
                comparador = comparador.reversed();
                break;

            case "Mais recentes":
                comparador = Comparator.comparingInt(
                    ItemAcervo::getAnoPublicacao
                ).reversed();
                break;

            case "Mais antigos":
                comparador = Comparator.comparingInt(
                    ItemAcervo::getAnoPublicacao
                );
                break;

            default:
                break;
        }

        resultados.sort(
            comparador.thenComparingInt(ItemAcervo::getId)
        );
    }
}
