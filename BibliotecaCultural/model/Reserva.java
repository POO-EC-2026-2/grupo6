
package model;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import persistence.LocalDateStringType;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa a solicitação de reserva de um material por um leitor.
 */
@DatabaseTable(tableName = "reserva")
public class Reserva {

    @DatabaseField(generatedId = true, columnName = "id")
    private int id;

    @DatabaseField(
        foreign = true,
        canBeNull = false,
        columnName = "leitor_id"
    )
    private Leitor leitor;

    @DatabaseField(
        foreign = true,
        canBeNull = false,
        columnName = "material_id"
    )
    private ItemAcervo material;

    @DatabaseField(
        canBeNull = false,
        columnName = "data_solicitacao",
        persisterClass = LocalDateStringType.class
    )
    private LocalDate dataSolicitacao;

    @DatabaseField(
        canBeNull = false,
        columnName = "status",
        dataType = DataType.ENUM_STRING
    )
    private StatusReserva status;

    /**
     * Construtor sem argumentos exigido pelo ORMLite.
     */
    protected Reserva() {
    }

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
