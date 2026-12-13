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
import service.capas.ProvedorCapas;
import service.capas.ResultadoCapa;

public class BuscaCapasDialog extends Dialog<ResultadoCapa> {

    private final ProvedorCapas provedor;
    private final TextField pesquisa = new TextField();
    private final ListView<ResultadoCapa> resultados = new ListView<>();
    private final ImageView previa = new ImageView();

    private final Label estado = EstiloVisual.texto("Digite um título, autor ou ISBN.");
    private final Label estadoPrevia = EstiloVisual.texto("Selecione um resultado.");
    private final Button buscar = EstiloVisual.botaoPrincipal("Pesquisar");

    private final ButtonType usar = new ButtonType("Usar esta capa", ButtonBar.ButtonData.OK_DONE);
    private final PauseTransition limitePrevia = new PauseTransition(Duration.seconds(20));

    private Button confirmar;
    private Task<List<ResultadoCapa>> tarefa;
    private Image imagem;

    public BuscaCapasDialog(ProvedorCapas provedor, String termoInicial) {
        this.provedor = provedor;

        setTitle("Theoria - Pesquisar capa online");
        setResizable(true);

        DialogPane painel = getDialogPane();

        painel.setPrefWidth(780);
        painel.setPrefHeight(540);
        painel.setStyle(EstiloVisual.fundoGradiente());

        pesquisa.setText(termoInicial);
        pesquisa.setPromptText("Título, autor ou ISBN...");

        pesquisa.setStyle("-fx-background-color: " + EstiloVisual.painel() + "; -fx-text-fill: " + EstiloVisual.texto() + "; -fx-prompt-text-fill: " + EstiloVisual.secundario() + "; -fx-padding: 12; -fx-background-radius: 8;");

        HBox.setHgrow(pesquisa, Priority.ALWAYS);

        buscar.setOnAction(e -> pesquisar());
        pesquisa.setOnAction(e -> pesquisar());

        HBox barra = new HBox(12, pesquisa, buscar);

        resultados.setPrefWidth(410);
        resultados.setPlaceholder(EstiloVisual.texto("Nenhuma pesquisa realizada."));

        resultados.setStyle("-fx-control-inner-background: " + EstiloVisual.painel() + "; -fx-text-background-color: " + EstiloVisual.texto() + "; -fx-accent: " + EstiloVisual.selecao() + "; -fx-background-radius: 8;");

        resultados.getSelectionModel().selectedItemProperty().addListener(
            (obs, anterior, atual) -> carregarPrevia(atual)
        );

        previa.setFitWidth(200);
        previa.setFitHeight(300);
        previa.setPreserveRatio(true);
        previa.setSmooth(true);

        StackPane suporte = new StackPane(previa);
        suporte.setPrefSize(200, 300);
        suporte.setStyle(EstiloVisual.superficie());

        estadoPrevia.setWrapText(true);
        estadoPrevia.setMaxWidth(220);

        VBox painelPrevia = new VBox(12, EstiloVisual.texto("PRÉ-VISUALIZAÇÃO"), suporte, estadoPrevia);
        painelPrevia.setAlignment(Pos.TOP_CENTER);

        HBox area = new HBox(18, resultados, painelPrevia);

        HBox.setHgrow(resultados, Priority.ALWAYS);
        VBox.setVgrow(area, Priority.ALWAYS);

        VBox conteudo = new VBox(14,
            EstiloVisual.titulo("Encontre uma capa"),
            EstiloVisual.texto("Catálogo: " + provedor.getNome()),
            barra, estado, area
        );

        conteudo.setPadding(new Insets(16));

        painel.setContent(conteudo);
        painel.getButtonTypes().addAll(usar, ButtonType.CANCEL);

        confirmar = (Button) painel.lookupButton(usar);
        confirmar.setDisable(true);

        EstiloVisual.aplicarBotao(confirmar, true);

        Button cancelar = (Button) painel.lookupButton(ButtonType.CANCEL);
        cancelar.setText("Cancelar");

        EstiloVisual.aplicarBotao(cancelar, false);

        setResultConverter(botao -> {
            if (botao == usar && imagemValida()) {
                return resultados.getSelectionModel().getSelectedItem();
            }

            return null;
        });

        setOnHidden(e -> {
            if (tarefa != null) {
                tarefa.cancel();
                tarefa = null;
            }

            limitePrevia.stop();

            if (imagem != null && imagem.getProgress() < 1) {
                imagem.cancel();
            }
        });
    }

    private void pesquisar() {
        String termo = pesquisa.getText().trim();

        if (termo.isEmpty()) {
            estado.setText("Digite um termo para pesquisar.");
            return;
        }

        if (tarefa != null) {
            return;
        }

        resultados.getItems().clear();
        limparPrevia();

        estado.setText("Pesquisando no catálogo...");
        buscar.setDisable(true);

        Task<List<ResultadoCapa>> consulta = new Task<>() {
            @Override
            protected List<ResultadoCapa> call() throws Exception {
                return provedor.pesquisar(termo);
            }
        };

        tarefa = consulta;

        consulta.setOnSucceeded(e -> {
            if (tarefa != consulta) {
                return;
            }

            resultados.getItems().setAll(consulta.getValue());

            estado.setText(resultados.getItems().isEmpty()
                ? "Nenhuma capa encontrada. Tente outro termo."
                : resultados.getItems().size() + " sugestões encontradas.");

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

            Throwable erro = consulta.getException();

            estado.setText("Falha na pesquisa: " + erro.getMessage());

            tarefa = null;
            buscar.setDisable(false);
        });

        Thread thread = new Thread(consulta, "theoria-busca-capas");
        thread.setDaemon(true);
        thread.start();
    }

    private void carregarPrevia(ResultadoCapa resultado) {
        limparPrevia();

        if (resultado == null) {
            return;
        }

        estadoPrevia.setText("Carregando imagem...");

        try {
            Image nova = new Image(resultado.getUrlImagem(), 420, 630, true, true, true);

            imagem = nova;
            previa.setImage(nova);

            nova.progressProperty().addListener(
                (obs, anterior, atual) -> atualizarEstado(nova)
            );

            nova.errorProperty().addListener(
                (obs, anterior, atual) -> atualizarEstado(nova)
            );

            limitePrevia.setOnFinished(e -> {
                if (imagem == nova && !imagemValida()) {
                    limparPrevia();
                    estadoPrevia.setText("Tempo limite de carregamento atingido.");
                }
            });

            limitePrevia.playFromStart();
            atualizarEstado(nova);

        } catch (RuntimeException ex) {
            limparPrevia();
            estadoPrevia.setText("Não foi possível carregar a imagem.");
        }
    }

    private void atualizarEstado(Image atual) {
        if (imagem != atual) {
            return;
        }

        if (atual.isError()) {
            limitePrevia.stop();
            confirmar.setDisable(true);
            estadoPrevia.setText("Capa indisponível.");
        } else if (imagemValida()) {
            limitePrevia.stop();
            confirmar.setDisable(false);
            estadoPrevia.setText("Imagem disponível. Você pode selecioná-la.");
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
        confirmar.setDisable(true);
        estadoPrevia.setText("Selecione um resultado.");
    }

    public Image getImagemSelecionada() {
        return imagemValida() ? imagem : null;
    }
}
