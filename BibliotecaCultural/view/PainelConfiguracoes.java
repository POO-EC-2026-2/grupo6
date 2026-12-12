package view;

import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import view.animacao.GerenciadorMovimento;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import view.tema.TemaVisual;
import view.tema.GerenciadorTema;

public class PainelConfiguracoes extends VBox {

    private final ComboBox<TemaVisual> temas = new ComboBox<>();
    private final HBox paleta = new HBox(8);
    private final Label estado = EstiloVisual.texto("");

    public PainelConfiguracoes(Consumer<TemaVisual> aoAplicar, Consumer<Boolean> aoMovimento, Runnable aoRestaurar) {
        setSpacing(18);

        temas.getItems().setAll(TemaVisual.values());
        temas.setValue(GerenciadorTema.getTemaAtual());
        temas.setMaxWidth(Double.MAX_VALUE);

        temas.setStyle(EstiloVisual.controles()
            + "-fx-background-radius: 8; -fx-font-size: 14px;");

        temas.setOnAction(e -> atualizarPaleta());

        Button aplicar = EstiloVisual.botaoPrincipal("Aplicar tema");
        Button restaurar = EstiloVisual.botao("Restaurar tema padrão");
        aplicar.setOnAction(e -> {
            if (temas.getValue() != null) {
                aoAplicar.accept(temas.getValue());
            }
        });

        restaurar.setOnAction(e -> aoAplicar.accept(TemaVisual.FOREST_ACRYLIC));

        HBox acoes = new HBox(10, aplicar, restaurar);

        VBox aparencia = new VBox(12, EstiloVisual.titulo("Aparência"), EstiloVisual.texto("Escolha a identidade visual da sua biblioteca."), temas, paleta, acoes, estado);

        aparencia.setPadding(new Insets(20));
        aparencia.setStyle(EstiloVisual.superficie());

        estado.setText("Tema atual: " + GerenciadorTema.getTemaAtual().getNome());
      

        CheckBox animacoes = new CheckBox("Ativar animações");

        animacoes.setSelected(GerenciadorMovimento.isAtivo());
        animacoes.setStyle("-fx-text-fill: " + EstiloVisual.texto() + "; -fx-font-size: 14px;");
        animacoes.setOnAction(e -> aoMovimento.accept(animacoes.isSelected()));

        VBox movimentos = new VBox(12, EstiloVisual.titulo("Animações e movimento"), EstiloVisual.texto("Controle os efeitos visuais do aplicativo."), animacoes, EstiloVisual.texto("Desative para uma interface com menos movimento."));

        movimentos.setPadding(new Insets(20));
        movimentos.setStyle(EstiloVisual.superficie());

        
        Button restaurarTudo = EstiloVisual.botao("Restaurar configurações padrão");

        
        restaurarTudo.setOnAction(e -> aoRestaurar.run());

        VBox preferencias = new VBox(12, EstiloVisual.titulo("Preferências"),    
        EstiloVisual.texto("Suas configurações são salvas automaticamente neste computador."), restaurarTudo);

        preferencias.setPadding(new Insets(20));
        preferencias.setStyle(EstiloVisual.superficie());

        getChildren().addAll(aparencia, movimentos, preferencias);

        atualizarPaleta();
    }

    private void atualizarPaleta() {
        TemaVisual tema = temas.getValue();

        if (tema == null) {
            return;
        }

        paleta.getChildren().clear();

        String[] cores = {
            tema.getMenu(), tema.getFundo(), tema.getPainel(),
            tema.getDestaque(), tema.getTexto(), tema.getSecundario()
        };

        String[] nomes = {
            "Menu", "Fundo", "Painel", "Destaque", "Texto", "Secundário"
        };

        for (int i = 0; i < cores.length; i++) {
            Region amostra = new Region();

            amostra.setMinHeight(48);
            amostra.setMaxWidth(Double.MAX_VALUE);

            amostra.setStyle("-fx-background-color: " + cores[i] + ";"
                + "-fx-background-radius: 8; -fx-border-radius: 8;"
                + "-fx-border-color: " + EstiloVisual.transparente(EstiloVisual.texto(), 0.2) + ";");

            VBox bloco = new VBox(5, amostra, EstiloVisual.texto(nomes[i]));

            bloco.setMaxWidth(Double.MAX_VALUE);

            HBox.setHgrow(bloco, Priority.ALWAYS);

            paleta.getChildren().add(bloco);
        }
    }
}
