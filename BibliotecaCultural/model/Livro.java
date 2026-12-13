

package model;

/**
 * Representa um livro do acervo.
 */
public class Livro extends ItemAcervo {

    private String isbn;
    private int numeroPaginas;

    /**
     * Construtor protegido para reconstrução.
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
     * O ID recebido não será utilizado como ID persistido.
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

    /**
     * Construtor para reconstrução de um livro persistido.
     */
    public Livro(
            int id,
            String titulo,
            String autor,
            int ano,
            boolean disponivel,
            boolean ativo,
            String caminhoCapa,
            String isbn,
            int paginas
    ) {
        super(
            id,
            titulo,
            autor,
            ano,
            disponivel,
            ativo,
            caminhoCapa
        );

        setIsbn(isbn);
        setNumeroPaginas(paginas);
    }

    public String getIsbn() {
        return isbn;
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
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
