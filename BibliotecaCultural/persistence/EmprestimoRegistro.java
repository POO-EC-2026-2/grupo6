
package persistence;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import model.Leitor;
import model.StatusEmprestimo;

/**
 * Registro de persistência dos empréstimos.
 *
 * A associação com o material é feita por MaterialRegistro,
 * nunca diretamente pela classe abstrata ItemAcervo.
 */
@DatabaseTable(tableName = "emprestimo")
public class EmprestimoRegistro {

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
        columnName = "data_emprestimo",
        persisterClass = LocalDateStringType.class
    )
    private java.time.LocalDate dataEmprestimo;

    @DatabaseField(
        canBeNull = false,
        columnName = "data_prevista_devolucao",
        persisterClass = LocalDateStringType.class
    )
    private java.time.LocalDate dataPrevistaDevolucao;

    @DatabaseField(
        canBeNull = true,
        columnName = "data_devolucao",
        persisterClass = LocalDateStringType.class
    )
    private java.time.LocalDate dataDevolucao;

    @DatabaseField(
        canBeNull = false,
        columnName = "status",
        dataType = DataType.ENUM_STRING
    )
    private StatusEmprestimo status;

    @DatabaseField(
        canBeNull = false,
        columnName = "quantidade_renovacoes"
    )
    private int quantidadeRenovacoes;

    /**
     * Construtor exigido pelo ORMLite.
     */
    protected EmprestimoRegistro() {
    }

    /**
     * Construtor para novos registros.
     */
    public EmprestimoRegistro(
            Leitor leitor,
            MaterialRegistro material,
            java.time.LocalDate dataEmprestimo,
            java.time.LocalDate dataPrevistaDevolucao,
            java.time.LocalDate dataDevolucao,
            StatusEmprestimo status,
            int quantidadeRenovacoes
    ) {
        setLeitor(leitor);
        setMaterial(material);
        setDataEmprestimo(dataEmprestimo);
        setDataPrevistaDevolucao(dataPrevistaDevolucao);
        setDataDevolucao(dataDevolucao);
        setStatus(status);
        setQuantidadeRenovacoes(quantidadeRenovacoes);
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

    public java.time.LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public java.time.LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public java.time.LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public int getQuantidadeRenovacoes() {
        return quantidadeRenovacoes;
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

    public void setDataEmprestimo(java.time.LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException(
                "Data do empréstimo é obrigatória."
            );
        }

        this.dataEmprestimo = data;
    }

    public void setDataPrevistaDevolucao(java.time.LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException(
                "Data prevista de devolução é obrigatória."
            );
        }

        if (dataEmprestimo != null && data.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException(
                "A data prevista não pode ser anterior ao empréstimo."
            );
        }

        this.dataPrevistaDevolucao = data;
    }

    public void setDataDevolucao(java.time.LocalDate data) {
        if (data != null && dataEmprestimo != null
                && data.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException(
                "A data de devolução não pode ser anterior ao empréstimo."
            );
        }

        this.dataDevolucao = data;
    }

    public void setStatus(StatusEmprestimo status) {
        if (status == null) {
            throw new IllegalArgumentException(
                "Status do empréstimo é obrigatório."
            );
        }

        this.status = status;
    }

    public void setQuantidadeRenovacoes(int quantidade) {
        if (quantidade < 0 || quantidade > 2) {
            throw new IllegalArgumentException(
                "Quantidade de renovações inválida."
            );
        }

        this.quantidadeRenovacoes = quantidade;
    }
}
