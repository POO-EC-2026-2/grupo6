
package view;

import java.util.List;
import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;
import service.catalogo.EdicaoService;
import service.catalogo.ResultadoObra;
import service.catalogo.ResultadoEdicao;

public class BuscaEdicoesDialog extends Dialog<ResultadoEdicao> {

    private final ResultadoObra obra;
    private final boolean somentePortugues;
    private final EdicaoService servico = new EdicaoService();

    private final ListView<ResultadoEdicao> edicoes = new ListView<>();
    private final ImageView previa = new ImageView();

    private final Label estado = EstiloVisual.texto("Consultando edições...");
    private final Label detalhes = EstiloVisual.texto("Selecione uma edição.");
    private final Label estadoCapa = EstiloVisual.texto("Nenhuma capa carregada.");

    private final Button carregar = EstiloVisual.botao("Carregar capa");
    private final CheckBox incluir = new CheckBox("Incluir capa no cadastro");

    private final ButtonType selecionar = new ButtonType("Utilizar edição", ButtonBar.ButtonData.OK_DONE);
    private final ButtonType pular = new ButtonType("Pular edição", ButtonBar.ButtonData.CANCEL_CLOSE);

    private final PauseTransition limitePrevia = new PauseTransition(Duration.seconds(20));

    private Task<List<ResultadoEdicao>> tarefa;
    private Image imagem;

    public BuscaEdicoesDialog(ResultadoObra obra) {
        this(obra, false);
    }

    public BuscaEdicoesDialog(ResultadoObra obra, boolean somentePortugues) {
        this.obra = obra;
        this.somentePortugues = somentePortugues;

        setTitle("Theoria - Selecionar edição");
        setResizable(true);

        DialogPane painel = getDialogPane();
        painel.setPrefWidth(850);
        painel.setPrefHeight(580);
        painel.setStyle(EstiloVisual.fundoGradiente());

        edicoes.setPrefWidth(480);
        edicoes.setPlaceholder(EstiloVisual.texto("Consultando catálogo..."));
        edicoes.setStyle(EstiloVisual.estiloLista());

        edicoes.getSelectionModel().selectedItemProperty().addListener(
            (obs, anterior, atual) -> mostrarEdicao(atual)
        );

        previa.setFitWidth(150);
        previa.setFitHeight(225);
        previa.setPreserveRatio(true);
        previa.setSmooth(true);

        StackPane suporte = new StackPane(previa);
        suporte.setPrefSize(150, 225);
        suporte.setMinSize(150, 225);
        suporte.setStyle(EstiloVisual.superficie());

        carregar.setDisable(true);
        carregar.setOnAction(e -> carregarCapa());

        incluir.setDisable(true);
        incluir.setStyle("-fx-text-fill: " + EstiloVisual.texto() + ";");

        detalhes.setWrapText(true);
        estadoCapa.setWrapText(true);

        VBox painelCapa = new VBox(10, EstiloVisual.texto("CAPA DA EDIÇÃO"),
            suporte, carregar, incluir, estadoCapa);

        painelCapa.setAlignment(Pos.TOP_CENTER);
        painelCapa.setPrefWidth(230);

        HBox area = new HBox(18, edicoes, painelCapa);
        HBox.setHgrow(edicoes, Priority.ALWAYS);
        VBox.setVgrow(area, Priority.ALWAYS);

        VBox informacoes = new VBox(8, EstiloVisual.texto("DADOS BIBLIOGRÁFICOS"), detalhes);
        informacoes.setPadding(new Insets(12));
        informacoes.setStyle(EstiloVisual.superficie());

        VBox conteudo = new VBox(12, EstiloVisual.titulo("Selecione uma edição"),
            EstiloVisual.texto(obra.getTitulo() + " - " + obra.getAutor()),
            estado, area, informacoes);

        conteudo.setPadding(new Insets(16));

        painel.setContent(conteudo);
        painel.getButtonTypes().addAll(selecionar, pular);

        Button confirmar = (Button) painel.lookupButton(selecionar);
        confirmar.disableProperty().bind(edicoes.getSelectionModel().selectedItemProperty().isNull());
        EstiloVisual.aplicarBotao(confirmar, true);

        Button cancelar = (Button) painel.lookupButton(pular);
        EstiloVisual.aplicarBotao(cancelar, false);

        setResultConverter(botao -> botao == selecionar
            ? edicoes.getSelectionModel().getSelectedItem() : null);

        setOnShown(e -> pesquisar());

        setOnHidden(e -> {
            if (tarefa != null) {
                tarefa.cancel();
                tarefa = null;
            }

            limitePrevia.stop();

            if (imagem != null && imagem.getProgress() < 1) {
                Image anterior = imagem;
                imagem = null;
                anterior.cancel();
            }
        });
    }

    private void pesquisar() {
        Task<List<ResultadoEdicao>> consulta = new Task<>() {
            @Override
            protected List<ResultadoEdicao> call() throws Exception {
                return servico.pesquisar(obra.getIdentificador(), somentePortugues);
            }
        };

        tarefa = consulta;

        consulta.setOnSucceeded(e -> {
            if (tarefa != consulta) {
                return;
            }

            edicoes.getItems().setAll(consulta.getValue());

            if (edicoes.getItems().isEmpty()) {
                estado.setText(somentePortugues
                    ? "Nenhuma edição em português entre as consultadas. Continue manualmente ou pesquise sem o filtro."
                    : "Nenhuma edição encontrada. Você pode continuar manualmente.");
            } else {
                estado.setText(edicoes.getItems().size() + " edições encontradas.");
            }

            tarefa = null;
        });

        consulta.setOnFailed(e -> {
            if (tarefa != consulta) {
                return;
            }

            estado.setText("Não foi possível consultar as edições. Você pode continuar manualmente.");
            tarefa = null;
        });

        Thread thread = new Thread(consulta, "theoria-busca-edicoes");
        thread.setDaemon(true);
        thread.start();
    }

    private void mostrarEdicao(ResultadoEdicao edicao) {
        limparPrevia();

        carregar.setDisable(edicao == null || !edicao.possuiCapa());

        if (edicao == null) {
            detalhes.setText("Selecione uma edição.");
            return;
        }

        detalhes.setText("Título: " + edicao.getTitulo()
            + "\nEditora: " + texto(edicao.getEditora())
            + "\nISBN: " + texto(edicao.getIsbn())
            + "\nIdioma: " + edicao.getDescricaoIdiomas()
            + "\nAno: " + numero(edicao.getAno())
            + " | Páginas: " + numero(edicao.getPaginas())
            + " | Volume: " + numero(edicao.getVolume()));

        estadoCapa.setText(edicao.possuiCapa()
            ? "Capa disponível para consulta."
            : "Esta edição não possui capa cadastrada.");
    }

    private String texto(String valor) {
        return valor == null || valor.isBlank() ? "Não informado" : valor;
    }

    private String numero(int valor) {
        return valor > 0 ? String.valueOf(valor) : "Não informado";
    }

    private void carregarCapa() {
        ResultadoEdicao edicao = edicoes.getSelectionModel().getSelectedItem();

        if (edicao == null || !edicao.possuiCapa()) {
            return;
        }

        limparPrevia();

        carregar.setDisable(true);
        estadoCapa.setText("Carregando capa...");

        try {
            Image nova = new Image(edicao.getUrlCapa(), 420, 630, true, true, true);

            imagem = nova;
            previa.setImage(nova);

            nova.progressProperty().addListener((obs, anterior, atual) -> atualizarCapa(nova));
            nova.errorProperty().addListener((obs, anterior, atual) -> atualizarCapa(nova));

            limitePrevia.setOnFinished(e -> {
                if (imagem == nova && !imagemValida()) {
                    limparPrevia();
                    carregar.setDisable(false);
                    estadoCapa.setText("Tempo limite atingido.");
                }
            });

            limitePrevia.playFromStart();
            atualizarCapa(nova);

        } catch (RuntimeException ex) {
            limparPrevia();
            carregar.setDisable(false);
            estadoCapa.setText("Não foi possível carregar a capa.");
        }
    }

    private void atualizarCapa(Image atual) {
        if (imagem != atual) {
            return;
        }

        if (atual.isError()) {
            limitePrevia.stop();
            carregar.setDisable(false);
            incluir.setDisable(true);
            estadoCapa.setText("Capa indisponível.");
        } else if (imagemValida()) {
            limitePrevia.stop();
            incluir.setDisable(false);
            estadoCapa.setText("Capa carregada. Marque a opção para incluí-la.");
        }
    }

    private boolean imagemValida() {
        return imagem != null && !imagem.isError() && imagem.getProgress() >= 1
            && imagem.getWidth() > 0 && imagem.getHeight() > 0;
    }

    private void limparPrevia() {
        limitePrevia.stop();

        Image anterior = imagem;
        imagem = null;

        if (anterior != null && anterior.getProgress() < 1) {
            anterior.cancel();
        }

        previa.setImage(null);
        incluir.setSelected(false);
        incluir.setDisable(true);
        estadoCapa.setText("Nenhuma capa carregada.");
    }

    public Image getCapaSelecionada() {
        return incluir.isSelected() && imagemValida() ? imagem : null;
    }
}
