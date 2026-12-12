
package view;

import java.util.List;
import java.util.Locale;

import controller.BibliotecaController;
import model.Leitor;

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
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

public class TelaLeitores extends VBox {

    private final BibliotecaController controller;

    private final ObservableList<Leitor> leitores =
        FXCollections.observableArrayList();

    private final FilteredList<Leitor> filtrados =
        new FilteredList<>(leitores, leitor -> true);

    private final TableView<Leitor> tabela = new TableView<>();

    private final TextField pesquisa = new TextField();

    private final Label contador = EstiloVisual.texto("");

    private final Label retorno = EstiloVisual.texto(
        "Gerencie os leitores cadastrados na biblioteca."
    );

    public TelaLeitores(BibliotecaController controller) {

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
        configurarBotoes();

        getChildren().addAll(
            pesquisa,
            criarBarraAcoes(),
            tabela,
            contador,
            retorno
        );

        VBox.setVgrow(tabela, Priority.ALWAYS);

        atualizarTabela();
    }

    private void configurarPesquisa() {

        pesquisa.setPromptText(
            "Pesquisar por nome, e-mail ou ID..."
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
            leitor -> leitor.getId(),
            65
        );

        criarColuna(
            "Nome",
            leitor -> leitor.getNome(),
            190
        );

        criarColuna(
            "E-mail",
            leitor -> leitor.getEmail(),
            230
        );

        criarColuna(
            "Status",
            leitor -> leitor.isAtivo()
                ? "Ativo"
                : "Inativo",
            100
        );

        SortedList<Leitor> ordenados =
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
                "Nenhum leitor encontrado."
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
            + "-fx-font-size: 13px;"
        );

        tabela.setPrefHeight(400);
    }

    private <V> void criarColuna(
        String titulo,
        java.util.function.Function<Leitor, V> valor,
        int largura
    ) {

        TableColumn<Leitor, V> coluna =
            new TableColumn<>(titulo);

        coluna.setPrefWidth(largura);

        coluna.setCellValueFactory(
            celula -> new ReadOnlyObjectWrapper<>(
                valor.apply(celula.getValue())
            )
        );

        tabela.getColumns().add(coluna);
    }

    private void configurarBotoes() {
        // Os botões são configurados em criarBarraAcoes().
    }

    private HBox criarBarraAcoes() {

        Button cadastrar =
            EstiloVisual.botaoPrincipal("+ Novo leitor");

        Button editar =
            EstiloVisual.botao("Editar");

        Button inativar =
            EstiloVisual.botao("Inativar");

        Button atualizar =
            EstiloVisual.botao("Atualizar lista");

        editar.disableProperty().bind(
            tabela.getSelectionModel()
                .selectedItemProperty()
                .isNull()
        );

        inativar.disableProperty().bind(
            tabela.getSelectionModel()
                .selectedItemProperty()
                .isNull()
        );

        cadastrar.setOnAction(e -> cadastrarLeitor());

        editar.setOnAction(e -> editarLeitor());

        inativar.setOnAction(e -> inativarLeitor());

        atualizar.setOnAction(e -> atualizarTabela());

        HBox botoes = new HBox(
            10,
            cadastrar,
            editar,
            inativar,
            atualizar
        );

        botoes.setAlignment(Pos.CENTER_LEFT);
        botoes.setSpacing(10);

        return botoes;
    }

    private void aplicarFiltro() {

        String termo = pesquisa.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

        filtrados.setPredicate(leitor -> {

            return String.valueOf(leitor.getId())
                    .contains(termo)

                || leitor.getNome()
                    .toLowerCase(Locale.ROOT)
                    .contains(termo)

                || leitor.getEmail()
                    .toLowerCase(Locale.ROOT)
                    .contains(termo);
        });

        contador.setText(
            filtrados.size()
            + " de "
            + leitores.size()
            + " leitores"
        );
    }

    public void atualizarTabela() {

        try {

            List<Leitor> resultado =
                controller.listarLeitores();

            leitores.setAll(resultado);

            aplicarFiltro();

            retorno.setText(
                "Lista de leitores atualizada com sucesso."
            );

        } catch (RuntimeException ex) {

            mostrarErro(
                "Não foi possível carregar os leitores.",
                ex
            );
        }
    }

    private void cadastrarLeitor() {

        Dialog<ButtonType> dialogo =
            criarFormulario(null);

        dialogo.showAndWait().ifPresent(resposta -> {

            if (resposta == ButtonType.OK) {

                TextField nome =
                    (TextField) dialogo.getDialogPane()
                        .lookup("#campoNome");

                TextField email =
                    (TextField) dialogo.getDialogPane()
                        .lookup("#campoEmail");

                try {

                    Leitor cadastrado =
                        controller.cadastrarLeitor(
                            nome.getText(),
                            email.getText()
                        );

                    atualizarTabela();

                    retorno.setText(
                        "Leitor cadastrado com sucesso. ID: "
                        + cadastrado.getId()
                    );

                } catch (RuntimeException ex) {

                    mostrarErro(
                        "Não foi possível cadastrar o leitor.",
                        ex
                    );
                }
            }
        });
    }

    private void editarLeitor() {

        Leitor selecionado =
            tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            return;
        }

        Dialog<ButtonType> dialogo =
            criarFormulario(selecionado);

        dialogo.showAndWait().ifPresent(resposta -> {

            if (resposta == ButtonType.OK) {

                TextField nome =
                    (TextField) dialogo.getDialogPane()
                        .lookup("#campoNome");

                TextField email =
                    (TextField) dialogo.getDialogPane()
                        .lookup("#campoEmail");

                try {

                    Leitor atualizado = new Leitor(
                        selecionado.getId(),
                        nome.getText(),
                        email.getText(),
                        selecionado.isAtivo()
                    );

                    boolean sucesso =
                        controller.atualizarLeitor(atualizado);

                    if (!sucesso) {
                        throw new IllegalArgumentException(
                            "O leitor não foi encontrado para atualização."
                        );
                    }

                    atualizarTabela();

                    retorno.setText(
                        "Leitor atualizado com sucesso."
                    );

                } catch (RuntimeException ex) {

                    mostrarErro(
                        "Não foi possível atualizar o leitor.",
                        ex
                    );
                }
            }
        });
    }

    private void inativarLeitor() {

        Leitor selecionado =
            tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            return;
        }

        if (!selecionado.isAtivo()) {

            retorno.setText(
                "Este leitor já está inativo."
            );

            return;
        }

        Alert confirmacao = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Deseja realmente inativar o leitor "
            + selecionado.getNome()
            + "?"
        );

        configurarAlerta(
            confirmacao,
            "Inativar leitor"
        );

        if (
            confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK
        ) {
            return;
        }

        try {

            boolean sucesso =
                controller.inativarLeitor(
                    selecionado.getId()
                );

            if (!sucesso) {
                throw new IllegalArgumentException(
                    "Não foi possível inativar o leitor."
                );
            }

            atualizarTabela();

            retorno.setText(
                "Leitor inativado. O histórico foi preservado."
            );

        } catch (RuntimeException ex) {

            mostrarErro(
                "Não foi possível inativar o leitor.",
                ex
            );
        }
    }

    private Dialog<ButtonType> criarFormulario(
        Leitor existente
    ) {

        Dialog<ButtonType> dialogo =
            new Dialog<>();

        dialogo.setTitle(
            existente == null
                ? "Theoria — Novo leitor"
                : "Theoria — Editar leitor"
        );

        dialogo.setResizable(true);

        DialogPane painel = dialogo.getDialogPane();

        painel.setStyle(
            EstiloVisual.fundoGradiente()
            + "-fx-base: " + EstiloVisual.painel() + ";"
            + "-fx-control-inner-background: "
            + EstiloVisual.painel() + ";"
            + "-fx-text-base-color: "
            + EstiloVisual.texto() + ";"
            + "-fx-font-size: 13px;"
        );

        painel.setPrefWidth(460);

        TextField nome = new TextField();

        nome.setId("campoNome");
        nome.setPromptText("Nome completo");

        TextField email = new TextField();

        email.setId("campoEmail");
        email.setPromptText("exemplo@email.com");

        configurarCampo(nome);
        configurarCampo(email);

        if (existente != null) {

            nome.setText(existente.getNome());
            email.setText(existente.getEmail());
        }

        Label erro = EstiloVisual.texto("");

        erro.setStyle(
            "-fx-text-fill: " + EstiloVisual.erroTexto() + ";"
            + "-fx-font-size: 12px;"
        );

        GridPane formulario = new GridPane();

        formulario.setHgap(12);
        formulario.setVgap(14);
        formulario.setPadding(new Insets(18));

        Label rotuloNome =
            EstiloVisual.texto("Nome completo");

        Label rotuloEmail =
            EstiloVisual.texto("E-mail");

        formulario.add(rotuloNome, 0, 0);
        formulario.add(nome, 0, 1);
        formulario.add(rotuloEmail, 0, 2);
        formulario.add(email, 0, 3);
        formulario.add(erro, 0, 4);

        GridPane.setHgrow(nome, Priority.ALWAYS);
        GridPane.setHgrow(email, Priority.ALWAYS);

        VBox conteudo = new VBox(
            12,
            EstiloVisual.titulo(
                existente == null
                    ? "Cadastrar leitor"
                    : "Editar leitor"
            ),
            EstiloVisual.texto(
                "Preencha os dados do leitor."
            ),
            formulario
        );

        conteudo.setPadding(new Insets(15));

        painel.setContent(conteudo);

        ButtonType salvar = ButtonType.OK;
        ButtonType cancelar = ButtonType.CANCEL;

        painel.getButtonTypes().addAll(
            salvar,
            cancelar
        );

        painel.lookupButton(salvar).setStyle(
            "-fx-background-color: " + EstiloVisual.destaque() + ";"
            + "-fx-text-fill: " + EstiloVisual.menu() + ";"
            + "-fx-font-weight: bold;"
        );

        painel.lookupButton(cancelar).setStyle(
            "-fx-background-color: " + EstiloVisual.painel() + ";"
            + "-fx-text-fill: " + EstiloVisual.texto() + ";"
        );

        painel.lookupButton(salvar).addEventFilter(
            javafx.event.ActionEvent.ACTION,
            evento -> {

                try {

                    new Leitor(
                        nome.getText(),
                        email.getText()
                    );

                    erro.setText("");

                } catch (RuntimeException ex) {

                    evento.consume();
                    erro.setText(ex.getMessage());
                }
            }
        );

        return dialogo;
    }

    private void configurarCampo(TextInputControl campo) {

        campo.setMaxWidth(Double.MAX_VALUE);

        campo.setStyle(
            EstiloVisual.fundo(EstiloVisual.fundo())
            + "-fx-text-fill: " + EstiloVisual.texto() + ";"
            + "-fx-prompt-text-fill: " + EstiloVisual.secundario() + ";"
            + "-fx-background-radius: 8;"
            + "-fx-border-radius: 8;"
            + "-fx-border-color: " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.23) + ";"
            + "-fx-padding: 10;"
        );
    }

    private void configurarAlerta(
        Alert alerta,
        String titulo
    ) {

        alerta.setTitle("Theoria — " + titulo);
        alerta.setHeaderText(null);

        Window janela = getScene() == null
            ? null
            : getScene().getWindow();

        if (janela != null) {
            alerta.initOwner(janela);
        }

        alerta.getDialogPane().setStyle(
            EstiloVisual.fundoGradiente()
            + "-fx-base: " + EstiloVisual.painel() + ";"
            + "-fx-text-base-color: " + EstiloVisual.texto() + ";"
        );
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
