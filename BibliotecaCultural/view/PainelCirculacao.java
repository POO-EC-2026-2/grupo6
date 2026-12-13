package view;

import controller.BibliotecaController;
import model.ItemAcervo;
import model.Reserva;
import model.StatusReserva;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Indicadores reais consultados no backend a cada visita ao painel. */
public class PainelCirculacao extends VBox {
    public PainelCirculacao(BibliotecaController controller) {
        setSpacing(12);
        getChildren().add(EstiloVisual.texto("CIRCULAÇÃO DO ACERVO"));
        try {
            int leitores = controller.listarLeitoresAtivos().size();
            int ativos = controller.listarEmprestimosAtivos().size();
            int atrasados = controller.listarEmprestimosAtrasados(LocalDate.now()).size();
            int reservas = 0;
            for (ItemAcervo m : controller.consultarAcervo()) {
                for (Reserva r : controller.listarReservasPorMaterial(m.getId())) {
                    if (r.getStatus() == StatusReserva.AGUARDANDO || r.getStatus() == StatusReserva.DISPONIVEL) reservas++;
                }
            }
            getChildren().add(new HBox(10, cartao("Leitores ativos", leitores), cartao("Empréstimos ativos", ativos),
                cartao("Atrasados", atrasados), cartao("Reservas ativas", reservas)));
        } catch (RuntimeException ex) {
            Label aviso = EstiloVisual.texto("Indicadores indisponíveis: " + ex.getMessage());
            aviso.setWrapText(true);
            aviso.setStyle("-fx-text-fill: " + EstiloVisual.erroTexto() + ";");
            getChildren().add(aviso);
        }
    }
    private VBox cartao(String nome, int total) {
        VBox card = new VBox(6, EstiloVisual.texto(nome), EstiloVisual.titulo(String.valueOf(total)));
        card.setPadding(new Insets(12));
        card.setStyle(EstiloVisual.superficie());
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }
}
