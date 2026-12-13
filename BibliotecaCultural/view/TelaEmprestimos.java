
package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import controller.BibliotecaController;
import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.StatusEmprestimo;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class TelaEmprestimos extends VBox {

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BibliotecaController controller;

    private final ObservableList<Emprestimo> emprestimos =
        FXCollections.observableArrayList();

    private final FilteredList<Emprestimo> filtrados =
        new FilteredList<>(emprestimos, emprestimo -> true);

    private final TableView<Emprestimo> tabela =
        new TableView<>();

    private final TextField pesquisa =
        new TextField();

    private final Label contador =
        EstiloVisual.texto("");

    private final Label retorno =
        EstiloVisual.texto(
            "Gerencie os empréstimos da biblioteca."
        );

    private boolean somenteAtrasados = false;

    public TelaEmprestimos(BibliotecaController controller) {

        if (controller == null) {
            throw new IllegalArgumentException(
                "O controller da biblioteca é obrigatório."
            );
        }

        this.controller = controller;

        setSpacing(14);
        setPadding(new Insets(18));
        setStyle(EstiloVisual.superficie());

        configurarPesquisa();
        configurarTabela();

        getChildren().addAll(
            criarBarraAcoes(),
            pesquisa,
            tabela,
            contador,
            retorno
        );

        VBox.setVgrow(tabela, Priority.ALWAYS);

        atualizarTabela();
    }

    private void configurarPesquisa() {

        pesquisa.setPromptText(
            "Pesquisar por ID, leitor ou material..."
        );

        pesquisa.setMaxWidth(Double.MAX_VALUE);

        pesquisa.setStyle(
            EstiloVisual.fundo(EstiloVisual.fundo())
            + "-fx-text-fill: " + EstiloVisual.texto() + ";"
            + "-fx-prompt-text-fill: " + EstiloVisual.secundario() + ";"
            + "-fx-background-radius: 9;"
            + "-fx-border-radius: 9;"
            + "-fx-border-color: " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.23) + ";"
            + "-fx-padding: 10;"
            + "-fx-font-size: 14px;"
        );

        pesquisa.textProperty().addListener(
            (obs, anterior, atual) -> aplicarFiltro()
        );
    }

    private void configurarTabela() {

        criarColuna(
            "ID",
            emprestimo -> emprestimo.getId(),
            55
        );

        criarColuna(
            "Leitor",
            emprestimo -> emprestimo.getLeitor().getNome(),
            145
        );

        criarColuna(
            "Material",
            emprestimo -> emprestimo.getMaterial().getTitulo(),
            160
        );

        criarColuna(
            "Empréstimo",
            emprestimo -> formatarData(
                emprestimo.getDataEmprestimo()
            ),
            100
        );

        criarColuna(
            "Devolução prevista",
            emprestimo -> formatarData(
                emprestimo.getDataPrevistaDevolucao()
            ),
            120
        );

        criarColuna(
            "Renovações",
            emprestimo -> emprestimo.getQuantidadeRenovacoes()
                + "/2",
            85
        );

        criarColuna(
            "Status",
            emprestimo -> emprestimo.isAtrasado(LocalDate.now())
                ? "Atrasado"
                : "Ativo",
            90
        );

        SortedList<Emprestimo> ordenados =
            new SortedList<>(filtrados);

        ordenados.comparatorProperty().bind(
            tabela.comparatorProperty()
        );

        tabela.setItems(ordenados);

        tabela.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabela.setPlaceholder(
            EstiloVisual.texto(
                "Nenhum empréstimo encontrado."
            )
        );

        tabela.setStyle(
            "-fx-base: " + EstiloVisual.painel() + ";"
            + "-fx-control-inner-background: "
            + EstiloVisual.painel() + ";"
            + "-fx-control-inner-background-alt: "
            + EstiloVisual.fundo() + ";"
            + "-fx-text-background-color: "
            + EstiloVisual.texto() + ";"
            + "-fx-accent: " + EstiloVisual.selecao() + ";"
            + "-fx-background-radius: 9;"
            + "-fx-border-radius: 9;"
            + "-fx-border-color: " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.22) + ";"
            + "-fx-focus-color: " + EstiloVisual.destaque() + ";"
            + "-fx-fixed-cell-size: 38px;"
            + "-fx-font-size: 12px;"
        );

        tabela.setPrefHeight(420);
    }

    private <V> void criarColuna(
        String titulo,
        Function<Emprestimo, V> valor,
        int largura
    ) {

        TableColumn<Emprestimo, V> coluna =
            new TableColumn<>(titulo);

        coluna.setPrefWidth(largura);

        coluna.setCellValueFactory(
            celula -> new ReadOnlyObjectWrapper<>(
                valor.apply(celula.getValue())
            )
        );

        tabela.getColumns().add(coluna);
    }

    private HBox criarBarraAcoes() {

        Button novo =
            EstiloVisual.botaoPrincipal("+ Novo empréstimo");

        Button ativos =
            EstiloVisual.botao("Empréstimos ativos");

        Button atrasados =
            EstiloVisual.botao("Atrasados");

        Button devolver =
            EstiloVisual.botao("Registrar devolução");

        Button renovar =
            EstiloVisual.botao("Renovar");

        Button atualizar =
            EstiloVisual.botao("Atualizar");

        devolver.disableProperty().bind(
            tabela.getSelectionModel()
                .selectedItemProperty()
                .isNull()
        );

        renovar.disableProperty().bind(
            tabela.getSelectionModel()
                .selectedItemProperty()
                .isNull()
        );

        novo.setOnAction(e -> cadastrarEmprestimo());

        ativos.setOnAction(e -> {
            somenteAtrasados = false;
            atualizarTabela();
        });

        atrasados.setOnAction(e -> {
            somenteAtrasados = true;
            atualizarTabela();
        });

        devolver.setOnAction(e -> registrarDevolucao());

        renovar.setOnAction(e -> renovarEmprestimo());

        atualizar.setOnAction(e -> atualizarTabela());

        HBox botoes = new HBox(
            9,
            novo,
            ativos,
            atrasados,
            devolver,
            renovar,
            atualizar
        );

        botoes.setAlignment(Pos.CENTER_LEFT);
        botoes.setSpacing(9);

        return botoes;
    }

    private String formatarData(LocalDate data) {

        if (data == null) {
            return "-";
        }

        return data.format(FORMATO_DATA);
    }

    private void aplicarFiltro() {

        String termo = pesquisa.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

        filtrados.setPredicate(emprestimo -> {

            return String.valueOf(emprestimo.getId())
                    .contains(termo)

                || emprestimo.getLeitor()
                    .getNome()
                    .toLowerCase(Locale.ROOT)
                    .contains(termo)

                || emprestimo.getMaterial()
                    .getTitulo()
                    .toLowerCase(Locale.ROOT)
                    .contains(termo);
        });

        contador.setText(
            filtrados.size()
            + " empréstimo(s) exibido(s)."
        );
    }

    public void atualizarTabela() {

        try {

            List<Emprestimo> resultado;

            if (somenteAtrasados) {

                resultado =
                    controller.listarEmprestimosAtrasados(
                        LocalDate.now()
                    );

                retorno.setText(
                    "Exibindo somente empréstimos atrasados."
                );

            } else {

                resultado =
                    controller.listarEmprestimosAtivos();

                retorno.setText(
                    "Exibindo empréstimos ativos."
                );
            }

            emprestimos.setAll(resultado);

            aplicarFiltro();

        } catch (RuntimeException ex) {

            mostrarErro(
                "Não foi possível carregar os empréstimos.",
                ex
            );
        }
    }

    private void cadastrarEmprestimo() {

        List<Leitor> leitores =
            controller.listarLeitoresAtivos();

        List<ItemAcervo> materiais =
            controller.consultarAcervo();

        materiais.removeIf(
            material ->
                !material.isAtivo()
                || !material.isDisponivel()
        );

        if (leitores.isEmpty()) {

            mostrarAviso(
                "Não existem leitores ativos cadastrados."
            );

            return;
        }

        if (materiais.isEmpty()) {

            mostrarAviso(
                "Não existem materiais disponíveis para empréstimo."
            );

            return;
        }

        Dialog<ButtonType> dialogo =
            new Dialog<>();

        dialogo.setTitle("Theoria — Novo empréstimo");
        dialogo.setResizable(true);

        dialogo.initOwner(
            getScene().getWindow()
        );

        dialogo.getDialogPane().setStyle(
            EstiloVisual.fundoGradiente()
            + "-fx-base: " + EstiloVisual.painel() + ";"
            + "-fx-text-base-color: " + EstiloVisual.texto() + ";"
        );

        ComboBox<Leitor> comboLeitor =
            new ComboBox<>(
                FXCollections.observableArrayList(leitores)
            );

        comboLeitor.setMaxWidth(Double.MAX_VALUE);

        comboLeitor.setConverter(
            new StringConverter<Leitor>() {

                @Override
                public String toString(Leitor leitor) {

                    if (leitor == null) {
                        return "";
                    }

                    return leitor.getId()
                        + " - "
                        + leitor.getNome()
                        + " (" + leitor.getEmail() + ")";
                }

                @Override
                public Leitor fromString(String texto) {
                    return null;
                }
            }
        );

        ComboBox<ItemAcervo> comboMaterial =
            new ComboBox<>(
                FXCollections.observableArrayList(materiais)
            );

        comboMaterial.setMaxWidth(Double.MAX_VALUE);

        comboMaterial.setConverter(
            new StringConverter<ItemAcervo>() {

                @Override
                public String toString(ItemAcervo material) {

                    if (material == null) {
                        return "";
                    }

                    return material.getId()
                        + " - "
                        + material.getTitulo();
                }

                @Override
                public ItemAcervo fromString(String texto) {
                    return null;
                }
            }
        );

        DatePicker dataEmprestimo =
            new DatePicker(LocalDate.now());

        dataEmprestimo.setMaxWidth(Double.MAX_VALUE);

        configurarCampo(comboLeitor);
        configurarCampo(comboMaterial);

        GridPane formulario = new GridPane();

        formulario.setHgap(12);
        formulario.setVgap(14);
        formulario.setPadding(new Insets(18));

        formulario.add(
            EstiloVisual.texto("Leitor"),
            0, 0
        );

        formulario.add(comboLeitor, 0, 1);

        formulario.add(
            EstiloVisual.texto("Material disponível"),
            0, 2
        );

        formulario.add(comboMaterial, 0, 3);

        formulario.add(
            EstiloVisual.texto("Data do empréstimo"),
            0, 4
        );

        formulario.add(dataEmprestimo, 0, 5);

        Label erro = EstiloVisual.texto("");

        formulario.add(erro, 0, 6);

        VBox conteudo = new VBox(
            12,
            EstiloVisual.titulo("Novo empréstimo"),
            EstiloVisual.texto(
                "Selecione o leitor, o material e a data."
            ),
            formulario
        );

        conteudo.setPadding(new Insets(15));

        dialogo.getDialogPane().setContent(conteudo);

        ButtonType salvar = ButtonType.OK;

        dialogo.getDialogPane().getButtonTypes().addAll(
            salvar,
            ButtonType.CANCEL
        );

        dialogo.getDialogPane().lookupButton(salvar)
            .setStyle(
                "-fx-background-color: " + EstiloVisual.destaque() + ";"
                + "-fx-text-fill: " + EstiloVisual.menu() + ";"
                + "-fx-font-weight: bold;"
            );

        dialogo.getDialogPane().lookupButton(salvar)
            .addEventFilter(
                javafx.event.ActionEvent.ACTION,
                evento -> {

                    if (comboLeitor.getValue() == null
                            || comboMaterial.getValue() == null
                            || dataEmprestimo.getValue() == null) {

                        evento.consume();

                        erro.setText(
                            "Preencha todos os campos."
                        );
                    }
                }
            );

        dialogo.showAndWait().ifPresent(resposta -> {

            if (resposta == ButtonType.OK) {

                try {

                    Emprestimo criado =
                        controller.realizarEmprestimo(
                            comboLeitor.getValue().getId(),
                            comboMaterial.getValue().getId(),
                            dataEmprestimo.getValue()
                        );

                    somenteAtrasados = false;
                    atualizarTabela();

                    retorno.setText(
                        "Empréstimo registrado. ID: "
                        + criado.getId()
                        + " | Devolução prevista: "
                        + formatarData(
                            criado.getDataPrevistaDevolucao()
                        )
                    );

                } catch (RuntimeException ex) {

                    mostrarErro(
                        "Não foi possível realizar o empréstimo.",
                        ex
                    );
                }
            }
        });
    }

    private void registrarDevolucao() {

        Emprestimo selecionado =
            tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            return;
        }

        Alert confirmacao = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Registrar a devolução do material "
            + selecionado.getMaterial().getTitulo()
            + " pelo leitor "
            + selecionado.getLeitor().getNome()
            + " com a data de hoje?"
        );

        configurarAlerta(
            confirmacao,
            "Registrar devolução"
        );

        if (
            confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK
        ) {
            return;
        }

        try {

            controller.registrarDevolucao(
                selecionado.getId(),
                LocalDate.now()
            );

            atualizarTabela();

            retorno.setText(
                "Devolução registrada com sucesso."
            );

        } catch (RuntimeException ex) {

            mostrarErro(
                "Não foi possível registrar a devolução.",
                ex
            );
        }
    }

    private void renovarEmprestimo() {

        Emprestimo selecionado =
            tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            return;
        }

        if (selecionado.getStatus() != StatusEmprestimo.ATIVO) {

            mostrarAviso(
                "Somente empréstimos ativos podem ser renovados."
            );

            return;
        }

        if (selecionado.isAtrasado(LocalDate.now())) {

            mostrarAviso(
                "Empréstimos atrasados não podem ser renovados."
            );

            return;
        }

        if (selecionado.getQuantidadeRenovacoes() >= 2) {

            mostrarAviso(
                "O limite de duas renovações já foi atingido."
            );

            return;
        }

        LocalDate novaData =
            selecionado.getDataPrevistaDevolucao().plusDays(
                selecionado.getMaterial()
                    .calcularPrazoDevolucao()
            );

        Alert confirmacao = new Alert(
            Alert.AlertType.CONFIRMATION,
            "A nova data prevista será "
            + formatarData(novaData)
            + ".\n\n"
            + "Confirma a renovação?"
        );

        configurarAlerta(
            confirmacao,
            "Renovar empréstimo"
        );

        if (
            confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK
        ) {
            return;
        }

        try {

            controller.renovarEmprestimo(
                selecionado.getId(),
                novaData
            );

            atualizarTabela();

            retorno.setText(
                "Empréstimo renovado até "
                + formatarData(novaData)
                + "."
            );

        } catch (RuntimeException ex) {

            mostrarErro(
                "Não foi possível renovar o empréstimo.",
                ex
            );
        }
    }

    private void configurarCampo(
        javafx.scene.control.Control campo
    ) {

        campo.setMaxWidth(Double.MAX_VALUE);

        campo.setStyle(
            EstiloVisual.fundo(EstiloVisual.fundo())
            + "-fx-text-fill: " + EstiloVisual.texto() + ";"
            + "-fx-background-radius: 8;"
            + "-fx-border-radius: 8;"
            + "-fx-border-color: " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.23) + ";"
            + "-fx-padding: 8;"
        );
    }

    private void configurarAlerta(
        Alert alerta,
        String titulo
    ) {

        alerta.setTitle("Theoria — " + titulo);
        alerta.setHeaderText(null);

        if (getScene() != null) {
            alerta.initOwner(getScene().getWindow());
        }

        alerta.getDialogPane().setStyle(
            EstiloVisual.fundoGradiente()
            + "-fx-base: " + EstiloVisual.painel() + ";"
            + "-fx-text-base-color: " + EstiloVisual.texto() + ";"
        );
    }

    private void mostrarAviso(String mensagem) {

        Alert alerta = new Alert(
            Alert.AlertType.WARNING,
            mensagem
        );

        configurarAlerta(
            alerta,
            "Atenção"
        );

        alerta.showAndWait();
    }

    private void mostrarErro(
        String mensagem,
        RuntimeException ex
    ) {

        retorno.setText(
            mensagem + " " + ex.getMessage()
        );

        Alert alerta = new Alert(
            Alert.AlertType.ERROR,
            mensagem + "\n" + ex.getMessage()
        );

        configurarAlerta(
            alerta,
            "Erro"
        );

        alerta.showAndWait();
    }
}
