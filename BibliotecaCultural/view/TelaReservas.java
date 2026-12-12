
package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import controller.BibliotecaController;
import model.ItemAcervo;
import model.Leitor;
import model.Reserva;
import model.StatusReserva;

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
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class TelaReservas extends VBox {

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BibliotecaController controller;

    private final ObservableList<Reserva> reservas =
        FXCollections.observableArrayList();

    private final FilteredList<Reserva> filtradas =
        new FilteredList<>(reservas, reserva -> true);

    private final TableView<Reserva> tabela =
        new TableView<>();

    private final TextField pesquisa =
        new TextField();

    private final javafx.scene.control.CheckBox mostrarEncerradas =
        new javafx.scene.control.CheckBox("Mostrar reservas encerradas");

    private final Label contador =
        EstiloVisual.texto("");

    private final Label retorno =
        EstiloVisual.texto(
            "Gerencie as reservas e acompanhe a fila de espera."
        );

    public TelaReservas(BibliotecaController controller) {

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
            mostrarEncerradas,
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
            + "-fx-prompt-text-fill: "
            + EstiloVisual.secundario() + ";"
            + "-fx-background-radius: 9;"
            + "-fx-border-radius: 9;"
            + "-fx-border-color: " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.23) + ";"
            + "-fx-padding: 10;"
            + "-fx-font-size: 14px;"
        );

        mostrarEncerradas.setStyle("-fx-text-fill: " + EstiloVisual.texto() + ";");
        mostrarEncerradas.selectedProperty().addListener((obs, anterior, atual) -> aplicarFiltro());

        pesquisa.textProperty().addListener(
            (obs, anterior, atual) -> aplicarFiltro()
        );
    }

    private void configurarTabela() {

        criarColuna(
            "ID",
            reserva -> reserva.getId(),
            55
        );

        criarColuna(
            "Leitor",
            reserva -> reserva.getLeitor().getNome(),
            150
        );

        criarColuna(
            "Material",
            reserva -> reserva.getMaterial().getTitulo(),
            190
        );

        criarColuna(
            "Solicitação",
            reserva -> reserva.getDataSolicitacao()
                .format(FORMATO_DATA),
            105
        );

        criarColuna(
            "Status",
            reserva -> formatarStatus(reserva.getStatus()),
            110
        );

        SortedList<Reserva> ordenadas =
            new SortedList<>(filtradas);

        ordenadas.comparatorProperty().bind(
            tabela.comparatorProperty()
        );

        tabela.setItems(ordenadas);

        tabela.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabela.setPlaceholder(
            EstiloVisual.texto(
                "Nenhuma reserva encontrada."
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
        Function<Reserva, V> valor,
        int largura
    ) {

        TableColumn<Reserva, V> coluna =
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

        Button cadastrar =
            EstiloVisual.botaoPrincipal("+ Nova reserva");

        Button cancelar =
            EstiloVisual.botao("Cancelar reserva");

        Button fila =
            EstiloVisual.botao("Consultar fila");

        Button atualizar =
            EstiloVisual.botao("Atualizar lista");

        cancelar.disableProperty().bind(
            tabela.getSelectionModel()
                .selectedItemProperty()
                .isNull()
        );

        fila.disableProperty().bind(
            tabela.getSelectionModel()
                .selectedItemProperty()
                .isNull()
        );

        cadastrar.setOnAction(e -> cadastrarReserva());

        cancelar.setOnAction(e -> cancelarReserva());

        fila.setOnAction(e -> consultarFila());

        atualizar.setOnAction(e -> atualizarTabela());

        HBox botoes = new HBox(
            10,
            cadastrar,
            cancelar,
            fila,
            atualizar
        );

        botoes.setAlignment(Pos.CENTER_LEFT);

        return botoes;
    }

    private String formatarStatus(StatusReserva status) {

        if (status == StatusReserva.AGUARDANDO) {
            return "Aguardando";
        }

        if (status == StatusReserva.DISPONIVEL) {
            return "Disponível";
        }

        if (status == StatusReserva.ATENDIDA) {
            return "Atendida";
        }

        return "Cancelada";
    }

    private void aplicarFiltro() {

        String termo = pesquisa.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

        filtradas.setPredicate(reserva -> {
            boolean ativa = reserva.getStatus() == StatusReserva.AGUARDANDO
                || reserva.getStatus() == StatusReserva.DISPONIVEL;
            if (!mostrarEncerradas.isSelected() && !ativa) return false;

            return String.valueOf(reserva.getId())
                    .contains(termo)

                || reserva.getLeitor().getNome()
                    .toLowerCase(Locale.ROOT)
                    .contains(termo)

                || reserva.getMaterial().getTitulo()
                    .toLowerCase(Locale.ROOT)
                    .contains(termo)

                || formatarStatus(reserva.getStatus())
                    .toLowerCase(Locale.ROOT)
                    .contains(termo);
        });

        contador.setText(
            filtradas.size()
            + " de "
            + reservas.size()
            + " reservas"
        );
    }

    public void atualizarTabela() {

        try {

            List<Reserva> resultado = new ArrayList<>();

            List<Leitor> leitores =
                controller.listarLeitores();

            for (Leitor leitor : leitores) {

                resultado.addAll(
                    controller.listarReservasPorLeitor(
                        leitor.getId()
                    )
                );
            }

            resultado.sort(
                Comparator.comparingInt(Reserva::getId)
            );

            reservas.setAll(resultado);

            aplicarFiltro();

            retorno.setText(
                "Histórico de reservas atualizado com sucesso."
            );

        } catch (RuntimeException ex) {

            mostrarErro(
                "Não foi possível carregar as reservas.",
                ex
            );
        }
    }

    private void cadastrarReserva() {

        Dialog<ButtonType> dialogo =
            criarFormularioReserva();

        dialogo.showAndWait().ifPresent(resposta -> {

            if (resposta != ButtonType.OK) {
                return;
            }

            @SuppressWarnings("unchecked")
            ComboBox<Leitor> campoLeitor =
                (ComboBox<Leitor>) dialogo.getDialogPane()
                    .lookup("#campoLeitor");

            @SuppressWarnings("unchecked")
            ComboBox<ItemAcervo> campoMaterial =
                (ComboBox<ItemAcervo>) dialogo.getDialogPane()
                    .lookup("#campoMaterial");

            Leitor leitor = campoLeitor.getValue();
            ItemAcervo material = campoMaterial.getValue();

            try {

                if (leitor == null || material == null) {
                    throw new IllegalArgumentException(
                        "Selecione um leitor e um material."
                    );
                }

                Reserva reserva = controller.realizarReserva(
                    leitor.getId(),
                    material.getId(),
                    LocalDate.now()
                );

                atualizarTabela();

                retorno.setText(
                    "Reserva cadastrada com sucesso. ID: "
                    + reserva.getId()
                );

            } catch (RuntimeException ex) {

                mostrarErro(
                    "Não foi possível cadastrar a reserva.",
                    ex
                );
            }
        });
    }

    private Dialog<ButtonType> criarFormularioReserva() {

        Dialog<ButtonType> dialogo = new Dialog<>();

        dialogo.setTitle("Theoria — Nova reserva");
        dialogo.setResizable(true);

        javafx.scene.control.DialogPane painel =
            dialogo.getDialogPane();

        painel.setStyle(
            EstiloVisual.fundoGradiente()
            + "-fx-base: " + EstiloVisual.painel() + ";"
            + "-fx-control-inner-background: "
            + EstiloVisual.painel() + ";"
            + "-fx-text-base-color: "
            + EstiloVisual.texto() + ";"
        );

        painel.setPrefWidth(480);

        ComboBox<Leitor> leitor = new ComboBox<>();

        leitor.setId("campoLeitor");
        leitor.setPromptText("Selecione o leitor");
        leitor.setMaxWidth(Double.MAX_VALUE);

        List<Leitor> leitores =
            controller.listarLeitoresAtivos();

        leitor.setItems(
            FXCollections.observableArrayList(leitores)
        );

        leitor.setConverter(new StringConverter<Leitor>() {

            @Override
            public String toString(Leitor valor) {
                return valor == null
                    ? ""
                    : valor.getNome() + " — ID " + valor.getId();
            }

            @Override
            public Leitor fromString(String texto) {
                return null;
            }
        });

        ComboBox<ItemAcervo> material = new ComboBox<>();

        material.setId("campoMaterial");
        material.setPromptText("Selecione o material");
        material.setMaxWidth(Double.MAX_VALUE);

        List<ItemAcervo> materiais = new ArrayList<>();

        for (ItemAcervo item : controller.consultarAcervo()) {
            if (item.isAtivo()) {
                materiais.add(item);
            }
        }

        material.setItems(
            FXCollections.observableArrayList(materiais)
        );

        material.setConverter(
            new StringConverter<ItemAcervo>() {

                @Override
                public String toString(ItemAcervo valor) {
                    return valor == null
                        ? ""
                        : valor.getTitulo()
                            + " — ID " + valor.getId();
                }

                @Override
                public ItemAcervo fromString(String texto) {
                    return null;
                }
            }
        );

        configurarCampo(leitor);
        configurarCampo(material);

        Label orientacao = EstiloVisual.texto(
            "A reserva será registrada com a data atual. "
            + "Materiais reservados seguem a fila de espera FIFO."
        );

        GridPane formulario = new GridPane();

        formulario.setHgap(12);
        formulario.setVgap(14);
        formulario.setPadding(new Insets(18));

        formulario.add(
            EstiloVisual.texto("Leitor"),
            0,
            0
        );

        formulario.add(leitor, 0, 1);

        formulario.add(
            EstiloVisual.texto("Material"),
            0,
            2
        );

        formulario.add(material, 0, 3);

        GridPane.setHgrow(leitor, Priority.ALWAYS);
        GridPane.setHgrow(material, Priority.ALWAYS);

        VBox conteudo = new VBox(
            12,
            EstiloVisual.titulo("Cadastrar reserva"),
            orientacao,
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

        ((Button) painel.lookupButton(salvar)).setText("Registrar reserva");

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

                if (leitor.getValue() == null
                        || material.getValue() == null) {

                    evento.consume();

                    mostrarAviso(
                        "Selecione um leitor e um material."
                    );
                }
            }
        );

        return dialogo;
    }

    private void cancelarReserva() {

        Reserva selecionada =
            tabela.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            return;
        }

        if (selecionada.getStatus() != StatusReserva.AGUARDANDO
                && selecionada.getStatus()
                    != StatusReserva.DISPONIVEL) {

            retorno.setText(
                "Somente reservas ativas podem ser canceladas."
            );

            return;
        }

        Alert confirmacao = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Deseja cancelar a reserva "
            + selecionada.getId()
            + " de "
            + selecionada.getLeitor().getNome()
            + "?"
        );

        configurarAlerta(
            confirmacao,
            "Cancelar reserva"
        );

        if (
            confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK
        ) {
            return;
        }

        try {

            controller.cancelarReserva(
                selecionada.getId()
            );

            atualizarTabela();

            retorno.setText(
                "Reserva cancelada. O histórico foi preservado."
            );

        } catch (RuntimeException ex) {

            mostrarErro(
                "Não foi possível cancelar a reserva.",
                ex
            );
        }
    }

    private void consultarFila() {

        Reserva selecionada =
            tabela.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            return;
        }

        try {

            List<Reserva> fila = controller.consultarFila(
                selecionada.getMaterial().getId()
            );

            StringBuilder mensagem = new StringBuilder();

            mensagem.append("Material: ")
                .append(selecionada.getMaterial().getTitulo())
                .append("\n\n");

            if (fila.isEmpty()) {

                mensagem.append(
                    "Não existem reservas aguardando na fila."
                );

            } else {

                mensagem.append("ORDEM FIFO\n\n");

                for (int i = 0; i < fila.size(); i++) {

                    Reserva reserva = fila.get(i);

                    mensagem.append(i + 1)
                        .append("º — ")
                        .append(reserva.getLeitor().getNome())
                        .append(" | Reserva #")
                        .append(reserva.getId())
                        .append(" | ")
                        .append(
                            reserva.getDataSolicitacao()
                                .format(FORMATO_DATA)
                        )
                        .append("\n");
                }
            }

            Alert alerta = new Alert(
                Alert.AlertType.INFORMATION,
                mensagem.toString()
            );

            configurarAlerta(
                alerta,
                "Fila de reservas"
            );

            alerta.showAndWait();

        } catch (RuntimeException ex) {

            mostrarErro(
                "Não foi possível consultar a fila.",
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
