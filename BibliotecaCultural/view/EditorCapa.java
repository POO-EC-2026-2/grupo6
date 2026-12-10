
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

    private final Label retorno =
        EstiloVisual.texto("PNG ou JPEG, até 10 MB.");

    private final Button remover =
        EstiloVisual.botao("Remover capa");

    private boolean alterado;

    public EditorCapa(ItemAcervo material) {

        this.material = material;

        setSpacing(12);
        setPadding(new Insets(16));
        setStyle(EstiloVisual.superficie());

        Button importar =
            EstiloVisual.botaoPrincipal(
                "Selecionar do computador"
            );

        importar.setOnAction(e -> importarCapa());

        remover.setOnAction(e -> removerCapa());

        VBox controles = new VBox(
            12,
            importar,
            remover,
            retorno
        );

        HBox editor = new HBox(
            16,
            previa,
            controles
        );

        getChildren().addAll(
            EstiloVisual.texto("CAPA DA OBRA"),
            editor
        );

        atualizarPrevia();
    }

    private void importarCapa() {

        FileChooser seletor = new FileChooser();

        seletor.setTitle("Selecionar capa da obra");

        seletor.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Imagens PNG e JPEG",
                "*.png", "*.jpg", "*.jpeg",
                "*.PNG", "*.JPG", "*.JPEG"
            )
        );

        File arquivo = seletor.showOpenDialog(
            getScene().getWindow()
        );

        if (arquivo == null) {
            return;
        }

        try {

            CapasSessao.importar(
                material.getId(),
                arquivo
            );

            alterado = true;

            atualizarPrevia();

            retorno.setText(
                "Capa importada nesta sessão."
            );

        } catch (IOException | RuntimeException ex) {

            retorno.setText(
                "Erro: " + ex.getMessage()
            );
        }
    }

    private void removerCapa() {

        if (CapasSessao.remover(material.getId())) {

            alterado = true;

            atualizarPrevia();

            retorno.setText("Capa removida.");
        }
    }

    private void atualizarPrevia() {

        previa.getChildren().setAll(
            CapasSessao.criarVisual(
                material, 110, 150
            )
        );

        remover.setDisable(
            !CapasSessao.possuiCapa(
                material.getId()
            )
        );
    }

    public boolean isAlterado() {
        return alterado;
    }
}
