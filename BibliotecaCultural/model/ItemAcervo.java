package model;

import java.time.Year;

public abstract class ItemAcervo {
    private final int id;
    private String titulo;
    private String autor;
    private int anoPublicacao;
    private boolean disponivel = true;

    public ItemAcervo(int id, String titulo, String autor, int anoPublicacao) {
        if (id <= 0) throw new IllegalArgumentException("ID deve ser positivo.");
        this.id = id;
        setTitulo(titulo);
        setAutor(autor);
        setAnoPublicacao(anoPublicacao);
    }
    protected static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty())
            throw new IllegalArgumentException("Preencha " + campo + ".");
        return valor.trim();
    }
    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public int getAnoPublicacao() { return anoPublicacao; }
    public boolean isDisponivel() { return disponivel; }
    public void setTitulo(String valor) { titulo = textoObrigatorio(valor, "Título"); }
    public void setAutor(String valor) { autor = textoObrigatorio(valor, "Autor"); }
    public void setAnoPublicacao(int ano) {
        if (ano <= 0 || ano > Year.now().getValue())
            throw new IllegalArgumentException("Ano de publicação inválido.");
        anoPublicacao = ano;
    }
    public void setDisponivel(boolean valor) { disponivel = valor; }
    public abstract int calcularPrazoDevolucao();
}
