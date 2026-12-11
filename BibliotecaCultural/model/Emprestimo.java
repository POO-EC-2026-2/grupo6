

package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa o empréstimo de um material por um leitor.
 *
 * Esta é uma entidade de domínio, sem dependência do ORMLite.
 */
public class Emprestimo {

    private static final int LIMITE_RENOVACOES = 2;

    private int id;
    private Leitor leitor;
    private ItemAcervo material;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private StatusEmprestimo status;
    private int quantidadeRenovacoes;

    /**
     * Construtor para registrar um novo empréstimo.
     */
    public Emprestimo(
            Leitor leitor,
            ItemAcervo material,
            LocalDate dataEmprestimo,
            LocalDate dataPrevistaDevolucao
    ) {
        setLeitor(leitor);
        setMaterial(material);
        setDataEmprestimo(dataEmprestimo);
        setDataPrevistaDevolucao(dataPrevistaDevolucao);

        this.dataDevolucao = null;
        this.status = StatusEmprestimo.ATIVO;
        this.quantidadeRenovacoes = 0;
    }

    /**
     * Construtor para reconstrução de registros persistidos.
     */
    public Emprestimo(
            int id,
            Leitor leitor,
            ItemAcervo material,
            LocalDate dataEmprestimo,
            LocalDate dataPrevistaDevolucao,
            LocalDate dataDevolucao,
            StatusEmprestimo status,
            int quantidadeRenovacoes
    ) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "ID do empréstimo deve ser positivo."
            );
        }

        this.id = id;

        setLeitor(leitor);
        setMaterial(material);
        setDataEmprestimo(dataEmprestimo);
        setDataPrevistaDevolucao(dataPrevistaDevolucao);
        setDataDevolucao(dataDevolucao);
        setStatus(status);

        if (quantidadeRenovacoes < 0
                || quantidadeRenovacoes > LIMITE_RENOVACOES) {
            throw new IllegalArgumentException(
                "Quantidade de renovações inválida."
            );
        }

        this.quantidadeRenovacoes = quantidadeRenovacoes;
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

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public int getQuantidadeRenovacoes() {
        return quantidadeRenovacoes;
    }

    public void setDataPrevistaDevolucao(LocalDate data) {
        Objects.requireNonNull(
            data,
            "Data prevista de devolução é obrigatória."
        );

        if (dataEmprestimo != null && data.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException(
                "A data prevista não pode ser anterior ao empréstimo."
            );
        }

        this.dataPrevistaDevolucao = data;
    }

    public void setDataDevolucao(LocalDate data) {
        if (data != null && dataEmprestimo != null
                && data.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException(
                "A data de devolução não pode ser anterior ao empréstimo."
            );
        }

        this.dataDevolucao = data;
    }

    public void setStatus(StatusEmprestimo status) {
        this.status = Objects.requireNonNull(
            status,
            "Status do empréstimo é obrigatório."
        );
    }

    public void incrementarRenovacoes() {
        if (quantidadeRenovacoes >= LIMITE_RENOVACOES) {
            throw new IllegalStateException(
                "Limite de duas renovações atingido."
            );
        }

        quantidadeRenovacoes++;
    }

    public boolean isAtrasado(LocalDate dataReferencia) {
        Objects.requireNonNull(
            dataReferencia,
            "Data de referência é obrigatória."
        );

        return status == StatusEmprestimo.ATIVO
            && dataPrevistaDevolucao != null
            && dataPrevistaDevolucao.isBefore(dataReferencia);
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

    private void setDataEmprestimo(LocalDate data) {
        this.dataEmprestimo = Objects.requireNonNull(
            data,
            "Data do empréstimo é obrigatória."
        );
    }
}
