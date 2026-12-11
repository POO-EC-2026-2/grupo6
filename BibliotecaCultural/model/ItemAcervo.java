package model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.time.Year;

@DatabaseTable(tableName = "material")
public abstract class ItemAcervo {

    @DatabaseField(generatedId = true, columnName = "id")
    private int id;

    @DatabaseField(canBeNull = false, columnName = "titulo")
    private String titulo;

    @DatabaseField(canBeNull = false, columnName = "autor")
    private String autor;

    @DatabaseField(canBeNull = false, columnName = "ano_publicacao")
    private int anoPublicacao;

    @DatabaseField(canBeNull = false, columnName = "disponivel")
    private boolean disponivel = true;

    @DatabaseField(canBeNull = false, columnName = "ativo")
    private boolean ativo = true;

    @DatabaseField(canBeNull = true, columnName = "caminho_capa")
    private String caminhoCapa;

    /**
     * Construtor sem argumentos exigido pelo ORMLite.
     * Utilizado na reconstrução de registros persistidos.
     */
    protected ItemAcervo() {
    }

    /**
     * Construtor principal para novos materiais.
     * O identificador será gerado pela persistência.
     */
    public ItemAcervo(String titulo, String autor, int anoPublicacao) {
        setTitulo(titulo);
        setAutor(autor);
        setAnoPublicacao(anoPublicacao);
        this.disponivel = true;
        this.ativo = true;
    }

    /**
     * Construtor de compatibilidade com o código anterior.
     *
     * O ID recebido é ignorado para impedir que a interface
     * determine ou sobrescreva o identificador do banco.
     */
    public ItemAcervo(
            int id,
            String titulo,
            String autor,
            int anoPublicacao
    ) {
        this(titulo, autor, anoPublicacao);
    }

    /**
     * Valida textos obrigatórios utilizados pelas subclasses.
     */
    protected static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Preencha " + campo + "."
            );
        }

        return valor.trim();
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
        if (anoPublicacao <= 0 ||
                anoPublicacao > Year.now().getValue()) {
            throw new IllegalArgumentException(
                    "Ano de publicação inválido."
            );
        }

        this.anoPublicacao = anoPublicacao;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void setCaminhoCapa(String caminhoCapa) {
        if (caminhoCapa == null || caminhoCapa.trim().isEmpty()) {
            this.caminhoCapa = null;
        } else {
            this.caminhoCapa = caminhoCapa.trim();
        }
    }

    /**
     * Calcula o prazo de devolução conforme o tipo de material.
     * Implementado pelas subclasses.
     */
    public abstract int calcularPrazoDevolucao();
}
