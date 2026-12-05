package model;

public class Livro extends ItemAcervo {
    private String isbn;
    private int numeroPaginas;
    public Livro(int id, String titulo, String autor, int ano, String isbn, int paginas) {
        super(id, titulo, autor, ano);
        setIsbn(isbn);
        setNumeroPaginas(paginas);
    }
    public String getIsbn() { return isbn; }
    public int getNumeroPaginas() { return numeroPaginas; }
    public void setIsbn(String valor) { isbn = textoObrigatorio(valor, "ISBN"); }
    public void setNumeroPaginas(int valor) {
        if (valor <= 0) throw new IllegalArgumentException("Páginas deve ser positivo.");
        numeroPaginas = valor;
    }
    // Regra proposta para demonstração; precisa de aprovação da equipe.
    @Override public int calcularPrazoDevolucao() { return 14; }
}
