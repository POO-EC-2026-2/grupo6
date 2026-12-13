package view;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import java.util.Collection;
import java.util.Locale;
import java.util.function.Function;

/** Componente de apresentação do acervo. Não é o armazenamento do sistema. */
public class TabelaAcervo extends VBox {

    private final TableView<Linha> tabela = new TableView<>();
    private final ObservableList<Linha> dados = FXCollections.observableArrayList();
    private final FilteredList<Linha> filtrados = new FilteredList<>(dados, item -> true);
    private final TextField pesquisa = new TextField();
    private final ComboBox<String> categoria = new ComboBox<>();
    private final Label contador = EstiloVisual.texto("");

    public TabelaAcervo() {
        setSpacing(12);
        setPadding(new Insets(14));
        setStyle(EstiloVisual.superficie());

        pesquisa.setPromptText("Pesquisar por título ou ID...");
        pesquisa.setStyle(EstiloVisual.fundo(EstiloVisual.fundo()) + "-fx-text-fill: " + EstiloVisual.texto() + ";"
            + "-fx-prompt-text-fill: " + EstiloVisual.secundario() + ";" + "-fx-background-radius: 8; -fx-padding: 10px;"
            + "-fx-font-size: 14px; -fx-focus-color: " + EstiloVisual.destaque() + ";");
        HBox.setHgrow(pesquisa, Priority.ALWAYS);

        categoria.getItems().addAll("Todos", "Livro", "Mangá", "HQ");
        categoria.setValue("Todos");
        categoria.setStyle("-fx-base: " + EstiloVisual.fundo() + ";" + "-fx-text-base-color: " + EstiloVisual.texto() + ";"
            + "-fx-background-radius: 8; -fx-font-size: 14px;" + "-fx-focus-color: " + EstiloVisual.destaque() + ";");
        Button limpar = EstiloVisual.botao("Limpar filtros");
        limpar.setOnAction(e -> {
            pesquisa.clear();
            categoria.setValue("Todos");
            aplicarFiltro();
        });
        HBox barra = new HBox(10, pesquisa, categoria, limpar);
        barra.setAlignment(Pos.CENTER_LEFT);

        criarColuna("ID", item -> item.id, 55);
        criarColuna("Título", item -> item.titulo, 210);
        criarColuna("Autor", item -> item.autor, 150);
        criarColuna("Tipo", item -> item.tipo, 85);
        criarColuna("Ano", item -> item.ano, 70);
        criarColuna("Status", item -> item.status, 110);

        SortedList<Linha> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenados);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setStyle("-fx-base: " + EstiloVisual.painel() + ";"
            + "-fx-control-inner-background: " + EstiloVisual.painel() + ";"
            + "-fx-control-inner-background-alt: " + EstiloVisual.fundo() + ";"
            + "-fx-text-background-color: " + EstiloVisual.texto() + ";"
            + "-fx-accent: " + EstiloVisual.selecao() + "; -fx-background-radius: 9; -fx-border-radius: 9; -fx-border-color: " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.22) + ";"
            + "-fx-focus-color: " + EstiloVisual.destaque() + ";" + "-fx-fixed-cell-size: 36px; -fx-font-size: 13px;");
        tabela.setPlaceholder(EstiloVisual.texto("Nenhum material para exibir."));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        pesquisa.textProperty().addListener((obs, anterior, atual) -> aplicarFiltro());
        categoria.setOnAction(e -> aplicarFiltro());
        getChildren().addAll(barra, tabela, contador);
        aplicarFiltro();
    }

    private <V> void criarColuna(String nome, Function<Linha, V> valor, int largura) {
        TableColumn<Linha, V> coluna = new TableColumn<>(nome);
        coluna.setPrefWidth(largura);
        coluna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(valor.apply(celula.getValue())));
        tabela.getColumns().add(coluna);
    }

    private void aplicarFiltro() {
        String termo = pesquisa.getText().trim().toLowerCase(Locale.ROOT);
        String tipo = categoria.getValue();
        filtrados.setPredicate(item -> {
            boolean correspondePesquisa = item.titulo.toLowerCase(Locale.ROOT).contains(termo)
                || String.valueOf(item.id).equals(termo);
            boolean correspondeCategoria = "Todos".equals(tipo) || item.tipo.equals(tipo);
            return correspondePesquisa && correspondeCategoria;
        });
        contador.setText(filtrados.size() + " de " + dados.size() + " materiais");
    }

    public void atualizar(Collection<Linha> materiais) {
        dados.setAll(materiais);
        aplicarFiltro();
    }

    public javafx.beans.binding.BooleanBinding semSelecao() {
        return tabela.getSelectionModel().selectedItemProperty().isNull();
    }

    public Linha getSelecionado() {
        return tabela.getSelectionModel().getSelectedItem();
    }

    /** Dados de exibição, obtidos futuramente dos objetos do model. */
    public static class Linha {
        private final int id;
        private final String titulo;
        private final String autor;
        private final String tipo;
        private final int ano;
        private final String status;

        public Linha(int id, String titulo, String autor, String tipo, int ano, String status) {
            this.id = id;
            this.titulo = titulo;
            this.autor = autor;
            this.tipo = tipo;
            this.ano = ano;
            this.status = status;
        }

        public int getId() {
            return id;
        }
    }
}
