

package model;

import java.time.Year;

/**
 * Representa a classe abstrata base dos materiais do acervo.
 *
 * A persistência é responsabilidade dos repositórios.
 * O mapeamento SQLite/ORMLite fica nas classes próprias
 * da camada de persistência.
 */
public abstract class ItemAcervo {

    private int id;
    private String titulo;
    private String autor;
    private int anoPublicacao;
    private boolean disponivel = true;
    private boolean ativo = true;
    private String caminhoCapa;

    /**
     * Construtor protegido para reconstrução de objetos.
     */
    protected ItemAcervo() {
    }

    /**
     * Construtor principal para novos materiais.
     */
    public ItemAcervo(
            String titulo,
            String autor,
            int anoPublicacao
    ) {
        setTitulo(titulo);
        setAutor(autor);
        setAnoPublicacao(anoPublicacao);

        this.disponivel = true;
        this.ativo = true;
    }

    /**
     * Construtor de compatibilidade.
     * O ID recebido não substitui o identificador do banco.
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
     * Construtor interno para reconstrução de registros persistidos.
     */
    protected ItemAcervo(
            int id,
            String titulo,
            String autor,
            int anoPublicacao,
            boolean disponivel,
            boolean ativo,
            String caminhoCapa
    ) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "ID do material deve ser positivo."
            );
        }

        setTitulo(titulo);
        setAutor(autor);
        setAnoPublicacao(anoPublicacao);

        this.id = id;
        this.disponivel = disponivel;
        this.ativo = ativo;
        setCaminhoCapa(caminhoCapa);
    }

    /**
     * Valida textos obrigatórios utilizados pelas subclasses.
     */
    protected static String textoObrigatorio(
            String valor,
            String campo
    ) {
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
        if (anoPublicacao <= 0
                || anoPublicacao > Year.now().getValue()) {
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
     * Calcula o prazo conforme o tipo concreto do material.
     */
    public abstract int calcularPrazoDevolucao();
}
