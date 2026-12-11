package service.catalogo;

public class ResultadoObra {

    private final String identificador;
    private final String titulo;
    private final String autor;
    private final int anoOriginal;
    private final long idCapa;

    public ResultadoObra(String identificador, String titulo, String autor, int anoOriginal, long idCapa) {
        this.identificador = identificador;
        this.titulo = titulo;
        this.autor = autor;
        this.anoOriginal = anoOriginal;
        this.idCapa = idCapa;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public int getAnoOriginal() {
        return anoOriginal;
    }

    public long getIdCapa() {
        return idCapa;
    }

    public boolean possuiCapa() {
        return idCapa > 0;
    }

    public String getUrlCapa() {
        return possuiCapa() ? "https://covers.openlibrary.org/b/id/" + idCapa + "-M.jpg?default=false" : "";
    }

    @Override
    public String toString() {
        String descricao = titulo;

        if (!autor.isBlank()) {
            descricao += " - " + autor;
        }

        if (anoOriginal > 0) {
            descricao += " (" + anoOriginal + ")";
        }

        return descricao;
    }
}
