
package persistence;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import model.Leitor;
import model.StatusReserva;

/**
 * Registro de persistência das reservas.
 *
 * A associação com o material é feita por MaterialRegistro,
 * nunca diretamente pela classe abstrata ItemAcervo.
 */
@DatabaseTable(tableName = "reserva")
public class ReservaRegistro {

    @DatabaseField(
        generatedId = true,
        columnName = "id"
    )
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
    private MaterialRegistro material;

    @DatabaseField(
        canBeNull = false,
        columnName = "data_solicitacao",
        persisterClass = LocalDateStringType.class
    )
    private java.time.LocalDate dataSolicitacao;

    @DatabaseField(
        canBeNull = false,
        columnName = "status",
        dataType = DataType.ENUM_STRING
    )
    private StatusReserva status;

    /**
     * Construtor exigido pelo ORMLite.
     */
    protected ReservaRegistro() {
    }

    /**
     * Construtor para novos registros.
     */
    public ReservaRegistro(
            Leitor leitor,
            MaterialRegistro material,
            java.time.LocalDate dataSolicitacao,
            StatusReserva status
    ) {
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

    public MaterialRegistro getMaterial() {
        return material;
    }

    public java.time.LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setLeitor(Leitor leitor) {
        if (leitor == null) {
            throw new IllegalArgumentException(
                "Leitor é obrigatório."
            );
        }

        this.leitor = leitor;
    }

    public void setMaterial(MaterialRegistro material) {
        if (material == null) {
            throw new IllegalArgumentException(
                "Material é obrigatório."
            );
        }

        this.material = material;
    }

    public void setDataSolicitacao(java.time.LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException(
                "Data da solicitação é obrigatória."
            );
        }

        this.dataSolicitacao = data;
    }

    public void setStatus(StatusReserva status) {
        if (status == null) {
            throw new IllegalArgumentException(
                "Status da reserva é obrigatório."
            );
        }

        this.status = status;
    }
}
