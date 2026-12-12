
package persistence;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

/**
 * Registro de persistência dos dados comuns dos materiais.
 *
 * Representa a tabela principal "material" no SQLite.
 * Os dados específicos de Livro e MangaHQs são armazenados
 * em suas respectivas tabelas.
 */
@DatabaseTable(tableName = "material")
public class MaterialRegistro {

    public static final String TIPO_LIVRO = "LIVRO";
    public static final String TIPO_MANGA_HQ = "MANGA_HQ";

    @DatabaseField(
        generatedId = true,
        columnName = "id"
    )
    private int id;

    @DatabaseField(
        canBeNull = false,
        columnName = "titulo"
    )
    private String titulo;

    @DatabaseField(
        canBeNull = false,
        columnName = "autor"
    )
    private String autor;

    @DatabaseField(
        canBeNull = false,
        columnName = "ano_publicacao"
    )
    private int anoPublicacao;

    @DatabaseField(
        canBeNull = false,
        columnName = "tipo_material"
    )
    private String tipoMaterial;

    @DatabaseField(
        canBeNull = false,
        columnName = "disponivel"
    )
    private boolean disponivel;

    @DatabaseField(
        canBeNull = false,
        columnName = "ativo"
    )
    private boolean ativo;

    @DatabaseField(
        columnName = "caminho_capa"
    )
    private String caminhoCapa;

    /**
     * Construtor sem argumentos exigido pelo ORMLite.
     */
    protected MaterialRegistro() {
    }

    /**
     * Construtor para novos registros.
     * O identificador será gerado pelo SQLite/ORMLite.
     */
    public MaterialRegistro(
            String titulo,
            String autor,
            int anoPublicacao,
            String tipoMaterial,
            boolean disponivel,
            boolean ativo,
            String caminhoCapa
    ) {
        setTitulo(titulo);
        setAutor(autor);
        setAnoPublicacao(anoPublicacao);
        setTipoMaterial(tipoMaterial);

        this.disponivel = disponivel;
        this.ativo = ativo;
        this.caminhoCapa = caminhoCapa;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public int getAnoPublicacao() {
        return anoPublicacao;
    }

    public String getTipoMaterial() {
        return tipoMaterial;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public String getCaminhoCapa() {
        return caminhoCapa;
    }

    public void setTitulo(String titulo) {
        this.titulo = textoObrigatorio(titulo, "Título");
    }

    public void setAutor(String autor) {
        this.autor = textoObrigatorio(autor, "Autor");
    }

    public void setAnoPublicacao(int anoPublicacao) {
        if (anoPublicacao <= 0) {
            throw new IllegalArgumentException(
                "Ano de publicação deve ser positivo."
            );
        }

        this.anoPublicacao = anoPublicacao;
    }

    public void setTipoMaterial(String tipoMaterial) {
        String tipo = textoObrigatorio(
            tipoMaterial,
            "Tipo do material"
        );

        if (!TIPO_LIVRO.equals(tipo)
                && !TIPO_MANGA_HQ.equals(tipo)) {
            throw new IllegalArgumentException(
                "Tipo de material inválido."
            );
        }

        this.tipoMaterial = tipo;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void setCaminhoCapa(String caminhoCapa) {
        this.caminhoCapa = caminhoCapa;
    }

    private String textoObrigatorio(
            String valor,
            String campo
    ) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(
                campo + " é obrigatório."
            );
        }

        return valor.trim();
    }
}
