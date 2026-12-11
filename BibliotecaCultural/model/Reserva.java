

package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa a solicitação de reserva de um material por um leitor.
 *
 * Esta é uma entidade de domínio, sem dependência do ORMLite.
 */
public class Reserva {

    private int id;
    private Leitor leitor;
    private ItemAcervo material;
    private LocalDate dataSolicitacao;
    private StatusReserva status;

    /**
     * Construtor para registrar uma nova reserva.
     */
    public Reserva(
            Leitor leitor,
            ItemAcervo material,
            LocalDate dataSolicitacao
    ) {
        setLeitor(leitor);
        setMaterial(material);
        setDataSolicitacao(dataSolicitacao);

        this.status = StatusReserva.AGUARDANDO;
    }

    /**
     * Construtor para reconstrução de registros persistidos.
     */
    public Reserva(
            int id,
            Leitor leitor,
            ItemAcervo material,
            LocalDate dataSolicitacao,
            StatusReserva status
    ) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "ID da reserva deve ser positivo."
            );
        }

        this.id = id;

        setLeitor(leitor);
        setMaterial(material);
        setDataSolicitacao(dataSolicitacao);
        setStatus(status);
    }

    public int getId() {
        return id;
    }

    public Leitor getLeitor() {
        return leitor;
    }

    public ItemAcervo getMaterial() {
        return material;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = Objects.requireNonNull(
            status,
            "Status da reserva é obrigatório."
        );
    }

    private void setLeitor(Leitor leitor) {
        this.leitor = Objects.requireNonNull(
            leitor,
            "Leitor é obrigatório."
        );
    }

    private void setMaterial(ItemAcervo material) {
        this.material = Objects.requireNonNull(
            material,
            "Material é obrigatório."
        );
    }

    private void setDataSolicitacao(LocalDate dataSolicitacao) {
        this.dataSolicitacao = Objects.requireNonNull(
            dataSolicitacao,
            "Data de solicitação é obrigatória."
        );
    }
}

