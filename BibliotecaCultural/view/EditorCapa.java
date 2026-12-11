package view;

import java.io.File;
import java.io.IOException;
import model.ItemAcervo;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

public class EditorCapa extends VBox {

    private final ItemAcervo material;
    private final StackPane previa = new StackPane();

    private final Label orientacao = EstiloVisual.texto(
        "Proporção recomendada: 2:3\n" +
        "Exemplo: 600 x 900 pixels.\n" +
        "PNG ou JPEG, até 10 MB."
    );

    private final Label retorno = EstiloVisual.texto("");
    private final Button remover = EstiloVisual.botao("Remover capa");

    private boolean alterado;

    public EditorCapa(ItemAcervo material) {
        this.material = material;

        setSpacing(12);
        setPadding(new Insets(16));
        setStyle(EstiloVisual.superficie());

        Button importar = EstiloVisual.botaoPrincipal("Selecionar do computador");

        importar.setOnAction(e -> importarCapa());
        remover.setOnAction(e -> removerCapa());

        orientacao.setWrapText(true);
        retorno.setWrapText(true);

        VBox controles = new VBox(12, importar, remover, orientacao, retorno);
        HBox editor = new HBox(16, previa, controles);

        getChildren().addAll(EstiloVisual.texto("CAPA DA OBRA"), editor);

        atualizarPrevia();
    }

    private void importarCapa() {
        FileChooser seletor = new FileChooser();

        seletor.setTitle("Selecionar capa da obra");

        seletor.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Imagens PNG e JPEG", "*.png", "*.jpg", "*.jpeg", "*.PNG", "*.JPG", "*.JPEG")
        );

        File arquivo = seletor.showOpenDialog(getScene().getWindow());

        if (arquivo == null) {
            return;
        }

        try {
            CapasSessao.importar(material.getId(), arquivo);

            alterado = true;
            atualizarPrevia();

            if (CapasSessao.proporcaoIdeal(material.getId())) {
                retorno.setText("Capa importada. Proporção adequada!");
                retorno.setStyle("-fx-text-fill: #B9CAA7;");
            } else {
                retorno.setText("Capa importada.\nRecomendamos imagens na proporção 2:3 para melhor aproveitamento do espaço.");
                retorno.setStyle("-fx-text-fill: #D9B477;");
            }

        } catch (IOException | RuntimeException ex) {
            retorno.setText("Erro: " + ex.getMessage());
            retorno.setStyle("-fx-text-fill: #D6A291;");
        }
    }

    private void removerCapa() {
        if (CapasSessao.remover(material.getId())) {
            alterado = true;
            atualizarPrevia();

            retorno.setText("Capa removida.");
            retorno.setStyle("-fx-text-fill: #B9CAA7;");
        }
    }

    private void atualizarPrevia() {
        previa.getChildren().setAll(CapasSessao.criarVisual(material, 110, 165));
        remover.setDisable(!CapasSessao.possuiCapa(material.getId()));
    }

    public boolean isAlterado() {
        return alterado;
    }
}
