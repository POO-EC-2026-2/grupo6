
package model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "livro")
public class Livro extends ItemAcervo {

    @DatabaseField(
        id = true,
        canBeNull = false,
        columnName = "material_id"
    )
    private int materialId;

    @DatabaseField(
        canBeNull = false,
        columnName = "isbn"
    )
    private String isbn;

    @DatabaseField(
        canBeNull = false,
        columnName = "numero_paginas"
    )
    private int numeroPaginas;

    /**
     * Construtor sem argumentos exigido pelo ORMLite.
     */
    protected Livro() {
        super();
    }

    /**
     * Construtor principal para novos livros.
     */
    public Livro(
            String titulo,
            String autor,
            int ano,
            String isbn,
            int paginas
    ) {
        super(titulo, autor, ano);
        setIsbn(isbn);
        setNumeroPaginas(paginas);
    }

    /**
     * Construtor de compatibilidade.
     * O ID recebido não é utilizado como identificador do banco.
     */
    public Livro(
            int id,
            String titulo,
            String autor,
            int ano,
            String isbn,
            int paginas
    ) {
        this(titulo, autor, ano, isbn, paginas);
    }

    public int getMaterialId() {
        return materialId;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
    }

    /**
     * Vincula o registro específico ao material já persistido.
     * Deve ser chamado pela camada de persistência.
     */
    public void setMaterialId(int materialId) {
        if (materialId <= 0) {
            throw new IllegalArgumentException(
                "ID do material deve ser positivo."
            );
        }

        this.materialId = materialId;
    }

    public void setIsbn(String isbn) {
        this.isbn = textoObrigatorio(isbn, "ISBN");
    }

    public void setNumeroPaginas(int numeroPaginas) {
        if (numeroPaginas <= 0) {
            throw new IllegalArgumentException(
                "Páginas deve ser positivo."
            );
        }

        this.numeroPaginas = numeroPaginas;
    }

    /**
     * Livros possuem prazo de empréstimo de 14 dias.
     */
    @Override
    public int calcularPrazoDevolucao() {
        return 14;
    }
}
