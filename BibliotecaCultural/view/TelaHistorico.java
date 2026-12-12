package view;

import controller.BibliotecaController;
import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Consulta somente leitura do histórico persistido de circulação. */
public class TelaHistorico extends VBox {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final BibliotecaController controller;
    private final TableView<Emprestimo> tabela = new TableView<>();
    private final ComboBox<String> leitores = new ComboBox<>();
    private final ComboBox<String> materiais = new ComboBox<>();
    private final Map<String, Integer> idsLeitores = new LinkedHashMap<>();
    private final Map<String, Integer> idsMateriais = new LinkedHashMap<>();
    private final Label retorno = EstiloVisual.texto("Escolha um leitor ou material para consultar.");

    public TelaHistorico(BibliotecaController controller) {
        this.controller = controller;
        setSpacing(14);
        setPadding(new Insets(14));
        setStyle(EstiloVisual.superficie());
        leitores.setPromptText("Selecione um leitor");
        materiais.setPromptText("Selecione um material");
        leitores.setStyle(EstiloVisual.controles());
        materiais.setStyle(EstiloVisual.controles());
        leitores.setMaxWidth(Double.MAX_VALUE);
        materiais.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(leitores, Priority.ALWAYS);
        HBox.setHgrow(materiais, Priority.ALWAYS);
        Button porLeitor = EstiloVisual.botaoPrincipal("Consultar leitor");
        Button porMaterial = EstiloVisual.botaoPrincipal("Consultar material");
        porLeitor.disableProperty().bind(leitores.valueProperty().isNull());
        porMaterial.disableProperty().bind(materiais.valueProperty().isNull());
        porLeitor.setOnAction(e -> consultar(true));
        porMaterial.setOnAction(e -> consultar(false));
        tabela.setStyle(EstiloVisual.estiloLista());
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(EstiloVisual.texto("Nenhum registro para exibir."));
        tabela.getColumns().add(coluna("ID", e -> String.valueOf(e.getId())));
        tabela.getColumns().add(coluna("Leitor", e -> e.getLeitor().getNome()));
        tabela.getColumns().add(coluna("Material", e -> e.getMaterial().getTitulo()));
        tabela.getColumns().add(coluna("Empréstimo", e -> formatar(e.getDataEmprestimo())));
        tabela.getColumns().add(coluna("Prazo", e -> formatar(e.getDataPrevistaDevolucao())));
        tabela.getColumns().add(coluna("Devolução", e -> formatar(e.getDataDevolucao())));
        tabela.getColumns().add(coluna("Status", TelaHistorico::status));
        tabela.getColumns().add(coluna("Renovações", e -> String.valueOf(e.getQuantidadeRenovacoes())));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        retorno.setWrapText(true);
        getChildren().addAll(new HBox(10, leitores, porLeitor), new HBox(10, materiais, porMaterial), tabela, retorno);
        try {
            for (Leitor l : controller.listarLeitores()) {
                String nome = l.getId() + " — " + l.getNome();
                idsLeitores.put(nome, l.getId());
                leitores.getItems().add(nome);
            }
            for (ItemAcervo m : controller.consultarAcervo()) {
                String nome = m.getId() + " — " + m.getTitulo();
                idsMateriais.put(nome, m.getId());
                materiais.getItems().add(nome);
            }
        } catch (RuntimeException ex) { falha(ex); }
    }

    private void consultar(boolean leitor) {
        try {
            Integer id = leitor ? idsLeitores.get(leitores.getValue()) : idsMateriais.get(materiais.getValue());
            if (id == null) return;
            List<Emprestimo> dados = leitor ? controller.consultarHistoricoPorLeitor(id)
                : controller.consultarHistoricoPorMaterial(id);
            tabela.getItems().setAll(dados);
            retorno.setText(dados.size() + " registro(s) encontrado(s).");
            retorno.setStyle("-fx-text-fill: " + EstiloVisual.secundario() + ";");
        } catch (RuntimeException ex) {
            tabela.getItems().clear();
            falha(ex);
        }
    }
    private void falha(RuntimeException ex) {
        retorno.setText("Não foi possível consultar: " + ex.getMessage());
        retorno.setStyle("-fx-text-fill: " + EstiloVisual.erroTexto() + ";");
    }
    private static TableColumn<Emprestimo,String> coluna(String nome, Function<Emprestimo,String> valor) {
        TableColumn<Emprestimo,String> c = new TableColumn<>(nome);
        c.setCellValueFactory(d -> new ReadOnlyStringWrapper(valor.apply(d.getValue())));
        return c;
    }
    private static String formatar(LocalDate data) { return data == null ? "—" : DATA.format(data); }
    private static String status(Emprestimo e) {
        if (e.isAtrasado(LocalDate.now())) return "Atrasado";
        return String.valueOf(e.getStatus());
    }
}
