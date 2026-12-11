
package view;

import java.util.List;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import service.catalogo.CatalogoService;
import service.catalogo.ResultadoObra;

public class BuscaObrasDialog extends Dialog<ResultadoObra> {

    private final CatalogoService catalogo = new CatalogoService();
    private final TextField pesquisa = new TextField();
    private final ListView<ResultadoObra> resultados = new ListView<>();

    private final Label estado = EstiloVisual.texto("Pesquise por título, autor ou ISBN.");
    private final Label detalhes = EstiloVisual.texto("Selecione uma obra para conferir os dados.");
    private final Button buscar = EstiloVisual.botaoPrincipal("Pesquisar");

    private final ButtonType selecionar = new ButtonType("Utilizar esta obra", ButtonBar.ButtonData.OK_DONE);

    private Task<List<ResultadoObra>> tarefa;

    public BuscaObrasDialog(String termoInicial) {
        setTitle("Theoria - Catálogo online");
        setResizable(true);

        DialogPane painel = getDialogPane();
        painel.setPrefWidth(720);
        painel.setPrefHeight(540);
        painel.setStyle(EstiloVisual.fundoGradiente());

        pesquisa.setText(termoInicial);
        pesquisa.setPromptText("Título, autor ou ISBN...");

        pesquisa.setStyle("-fx-background-color: #202C24; -fx-text-fill: #E8E9DC; -fx-prompt-text-fill: #A3B3A0; -fx-padding: 12; -fx-background-radius: 8;");

        buscar.setOnAction(e -> pesquisar());
        pesquisa.setOnAction(e -> {
            e.consume();
            pesquisar();
        });

        HBox.setHgrow(pesquisa, Priority.ALWAYS);

        HBox barra = new HBox(12, pesquisa, buscar);

        resultados.setPlaceholder(EstiloVisual.texto("Nenhuma pesquisa realizada."));
        resultados.setPrefHeight(260);

        resultados.setStyle("-fx-control-inner-background: #202C24; -fx-text-background-color: #E8E9DC; -fx-accent: #405A43;");

        resultados.getSelectionModel().selectedItemProperty().addListener(
            (obs, anterior, atual) -> mostrarDetalhes(atual)
        );

        VBox informacoes = new VBox(8, EstiloVisual.texto("INFORMAÇÕES DA OBRA"), detalhes);

        informacoes.setPadding(new Insets(14));
        informacoes.setStyle(EstiloVisual.superficie());

        VBox conteudo = new VBox(14,
            EstiloVisual.titulo("Encontre sua próxima obra"),
            EstiloVisual.texto("Pesquise no catálogo da Open Library."),
            barra, estado, resultados, informacoes,
            EstiloVisual.texto("Ao selecionar uma obra, revise os dados da edição antes de salvar.")
        );

        conteudo.setPadding(new Insets(18));

        VBox.setVgrow(resultados, Priority.ALWAYS);

        painel.setContent(conteudo);
        painel.getButtonTypes().addAll(selecionar, ButtonType.CANCEL);

        Button confirmar = (Button) painel.lookupButton(selecionar);
        confirmar.disableProperty().bind(resultados.getSelectionModel().selectedItemProperty().isNull());

        EstiloVisual.aplicarBotao(confirmar, true);

        Button cancelar = (Button) painel.lookupButton(ButtonType.CANCEL);
        cancelar.setText("Cancelar");

        EstiloVisual.aplicarBotao(cancelar, false);

        setResultConverter(botao -> botao == selecionar
            ? resultados.getSelectionModel().getSelectedItem() : null);

        setOnHidden(e -> {
            if (tarefa != null) {
                tarefa.cancel();
                tarefa = null;
            }
        });
    }

    private void pesquisar() {
        String termo = pesquisa.getText().trim();

        if (termo.isEmpty()) {
            estado.setText("Digite um título, autor ou ISBN.");
            return;
        }

        if (tarefa != null) {
            return;
        }

        resultados.getItems().clear();

        estado.setText("Pesquisando no catálogo...");
        buscar.setDisable(true);

        Task<List<ResultadoObra>> consulta = new Task<>() {
            @Override
            protected List<ResultadoObra> call() throws Exception {
                return catalogo.pesquisar(termo);
            }
        };

        tarefa = consulta;

        consulta.setOnSucceeded(e -> {
            if (tarefa != consulta) {
                return;
            }

            resultados.getItems().setAll(consulta.getValue());

            estado.setText(resultados.getItems().isEmpty()
                ? "Nenhuma obra encontrada. Tente outro termo."
                : resultados.getItems().size() + " obras encontradas.");

            tarefa = null;
            buscar.setDisable(false);

            if (!resultados.getItems().isEmpty()) {
                resultados.getSelectionModel().selectFirst();
            }
        });

        consulta.setOnFailed(e -> {
            if (tarefa != consulta) {
                return;
            }

            estado.setText("Não foi possível pesquisar: " + consulta.getException().getMessage());

            tarefa = null;
            buscar.setDisable(false);
        });

        Thread thread = new Thread(consulta, "theoria-busca-obras");
        thread.setDaemon(true);
        thread.start();
    }

    private void mostrarDetalhes(ResultadoObra obra) {
        if (obra == null) {
            detalhes.setText("Selecione uma obra para conferir os dados.");
            return;
        }

        String autor = obra.getAutor().isBlank() ? "Não informado" : obra.getAutor();
        String ano = obra.getAnoOriginal() > 0 ? String.valueOf(obra.getAnoOriginal()) : "Não informado";
        String capa = obra.possuiCapa() ? "Disponível no catálogo" : "Não encontrada";

        detalhes.setText(
            "Título: " + obra.getTitulo() + "\n" +
            "Autor: " + autor + "\n" +
            "Publicação original: " + ano + "\n" +
            "Capa: " + capa + "\n" +
            "Fonte: Open Library"
        );
    }
}

