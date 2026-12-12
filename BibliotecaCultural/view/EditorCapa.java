
package view;

import java.io.File;
import java.io.IOException;

import model.ItemAcervo;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;

import service.capas.CapaService;
import service.capas.ProvedorCapas;
import service.capas.OpenLibraryService;
import service.capas.ResultadoCapa;

public class EditorCapa extends VBox {

    private static final ProvedorCapas PROVEDOR =
        new OpenLibraryService();

    private final ItemAcervo material;
    private final CapaService capaService;
    private final StackPane previa = new StackPane();

    private final Label orientacao = EstiloVisual.texto(
        "Proporção recomendada: 2:3\n" +
        "Exemplo: 600 x 900 pixels.\n" +
        "PNG ou JPEG, até 10 MB."
    );

    private final Label origem = EstiloVisual.texto("");
    private final Label retorno = EstiloVisual.texto("");
    private final Button remover =
        EstiloVisual.botao("Remover capa");

    private boolean alterado;

    public EditorCapa(
            ItemAcervo material,
            CapaService capaService
    ) {
        if (material == null || capaService == null) {
            throw new IllegalArgumentException(
                "O material e o serviço de capas são obrigatórios."
            );
        }

        this.material = material;
        this.capaService = capaService;

        setSpacing(12);
        setPadding(new Insets(16));
        setStyle(EstiloVisual.superficie());

        Button importar =
            EstiloVisual.botaoPrincipal("Selecionar do computador");

        Button pesquisar =
            EstiloVisual.botao("Pesquisar capa online");

        importar.setOnAction(e -> importarCapa());
        pesquisar.setOnAction(e -> buscarOnline());
        remover.setOnAction(e -> removerCapa());

        orientacao.setWrapText(true);
        retorno.setWrapText(true);

        VBox controles = new VBox(
            12,
            importar,
            pesquisar,
            remover,
            orientacao,
            origem,
            retorno
        );

        HBox editor = new HBox(16, previa, controles);

        getChildren().addAll(
            EstiloVisual.texto("CAPA DA OBRA"),
            editor
        );

        carregarCapaPersistida();
        atualizarPrevia();
    }

    private void carregarCapaPersistida() {
        try {
            Image imagem = capaService.carregar(material.getId());

            if (imagem != null) {
                CapasSessao.definir(material.getId(), imagem);
            }

        } catch (IOException | RuntimeException ex) {
            informarErro(ex);
        }
    }

    private void importarCapa() {
        FileChooser seletor = new FileChooser();

        seletor.setTitle("Selecionar capa da obra");

        seletor.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Imagens PNG e JPEG",
                "*.png",
                "*.jpg",
                "*.jpeg",
                "*.PNG",
                "*.JPG",
                "*.JPEG"
            )
        );

        File arquivo = seletor.showOpenDialog(
            getScene().getWindow()
        );

        if (arquivo == null) {
            return;
        }

        Image imagemAnterior =
            CapasSessao.obterImagem(material.getId());

        ResultadoCapa resultadoAnterior =
            CapasSessao.obterResultadoOnline(material.getId());

        try {
            CapasSessao.importar(material.getId(), arquivo);

            persistirNovaCapa(
                imagemAnterior,
                resultadoAnterior
            );

            informarProporcao("Capa importada.");

        } catch (IOException | RuntimeException ex) {
            restaurarCapaAnterior(
                imagemAnterior,
                resultadoAnterior
            );

            informarErro(ex);
        }
    }

    private void buscarOnline() {
        BuscaCapasDialog dialogo = new BuscaCapasDialog(
            PROVEDOR,
            material.getTitulo()
        );

        dialogo.initOwner(getScene().getWindow());

        dialogo.showAndWait().ifPresent(resultado -> {

            Image imagemAnterior =
                CapasSessao.obterImagem(material.getId());

            ResultadoCapa resultadoAnterior =
                CapasSessao.obterResultadoOnline(material.getId());

            try {
                CapasSessao.definirOnline(
                    material.getId(),
                    dialogo.getImagemSelecionada(),
                    resultado
                );

                persistirNovaCapa(
                    imagemAnterior,
                    resultadoAnterior
                );

                informarProporcao("Capa online adicionada.");

            } catch (IOException | RuntimeException ex) {
                restaurarCapaAnterior(
                    imagemAnterior,
                    resultadoAnterior
                );

                informarErro(ex);
            }
        });
    }

    private void persistirNovaCapa(
            Image imagemAnterior,
            ResultadoCapa resultadoAnterior
    ) throws IOException {

        Image novaImagem =
            CapasSessao.obterImagem(material.getId());

        try {
            capaService.salvar(
                material.getId(),
                novaImagem
            );

            alterado = true;
            atualizarPrevia();

        } catch (IOException | RuntimeException ex) {
            restaurarCapaAnterior(
                imagemAnterior,
                resultadoAnterior
            );

            throw ex;
        }
    }

    private void restaurarCapaAnterior(
            Image imagemAnterior,
            ResultadoCapa resultadoAnterior
    ) {
        try {
            if (imagemAnterior == null) {
                CapasSessao.remover(material.getId());
            } else if (resultadoAnterior != null) {
                CapasSessao.definirOnline(
                    material.getId(),
                    imagemAnterior,
                    resultadoAnterior
                );
            } else {
                CapasSessao.definir(
                    material.getId(),
                    imagemAnterior
                );
            }

        } catch (IOException | RuntimeException erroRestauracao) {
            informarErro(erroRestauracao);
        }

        atualizarPrevia();
    }

    private void removerCapa() {
        if (!CapasSessao.possuiCapa(material.getId())) {
            return;
        }

        try {
            capaService.remover(material.getId());

            CapasSessao.remover(material.getId());

            alterado = true;
            atualizarPrevia();

            retorno.setText("Capa removida.");
            retorno.setStyle("-fx-text-fill: " + EstiloVisual.sucesso() + ";");

        } catch (IOException | RuntimeException ex) {
            informarErro(ex);
        }
    }

    private void informarProporcao(String mensagem) {
        if (CapasSessao.proporcaoIdeal(material.getId())) {
            retorno.setText(
                mensagem + " Proporção adequada!"
            );

            retorno.setStyle("-fx-text-fill: " + EstiloVisual.sucesso() + ";");

        } else {
            retorno.setText(
                mensagem +
                "\nRecomendamos imagens na proporção 2:3."
            );

            retorno.setStyle("-fx-text-fill: " + EstiloVisual.aviso() + ";");
        }
    }

    private void informarErro(Exception ex) {
        retorno.setText("Erro: " + ex.getMessage());
        retorno.setStyle("-fx-text-fill: " + EstiloVisual.erroTexto() + ";");
    }

    private void atualizarPrevia() {
        previa.getChildren().setAll(
            CapasSessao.criarVisual(material, 110, 165)
        );

        String fonte = CapasSessao.obterOrigem(
            material.getId()
        );

        if ("OPEN_LIBRARY".equals(fonte)) {
            fonte = "Open Library";
        }

        origem.setText("Origem: " + fonte);

        remover.setDisable(
            !CapasSessao.possuiCapa(material.getId())
        );
    }

    public boolean isAlterado() {
        return alterado;
    }
}
