package service.capas;

public class ResultadoCapa {

    private final String titulo;
    private final String autor;
    private final String isbn;
    private final String urlImagem;
    private final String identificadorExterno;
    private final String origem;

    public ResultadoCapa(String titulo, String autor, String isbn, String urlImagem, String identificadorExterno, String origem) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.urlImagem = urlImagem;
        this.identificadorExterno = identificadorExterno;
        this.origem = origem;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getUrlImagem() {
        return urlImagem;
    }

    public String getIdentificadorExterno() {
        return identificadorExterno;
    }

    public String getOrigem() {
        return origem;
    }

    @Override
    public String toString() {
        return titulo + " - " + autor;
    }
}
