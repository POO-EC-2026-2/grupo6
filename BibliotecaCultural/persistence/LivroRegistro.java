
package persistence;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

/**
 * Registro de persistência dos dados específicos de Livro.
 *
 * A chave material_id também é chave estrangeira
 * para a tabela principal material.
 */
@DatabaseTable(tableName = "livro")
public class LivroRegistro {

    @DatabaseField(
        columnName = "material_id",
        id = true,
        foreign = true
    )
    private MaterialRegistro material;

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
     * Construtor exigido pelo ORMLite.
     */
    protected LivroRegistro() {
    }

    /**
     * Construtor para novos registros.
     */
    public LivroRegistro(
            MaterialRegistro material,
            String isbn,
            int numeroPaginas
    ) {
        setMaterial(material);
        setIsbn(isbn);
        setNumeroPaginas(numeroPaginas);
    }

    public MaterialRegistro getMaterial() {
        return material;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
    }

    public void setMaterial(MaterialRegistro material) {
        if (material == null) {
            throw new IllegalArgumentException(
                "Material é obrigatório."
            );
        }

        this.material = material;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "ISBN é obrigatório."
            );
        }

        this.isbn = isbn.trim();
    }

    public void setNumeroPaginas(int numeroPaginas) {
        if (numeroPaginas <= 0) {
            throw new IllegalArgumentException(
                "Número de páginas deve ser positivo."
            );
        }

        this.numeroPaginas = numeroPaginas;
    }
}
