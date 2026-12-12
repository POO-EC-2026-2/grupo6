
package service.catalogo;

import java.util.List;
import java.util.ArrayList;

public class ResultadoEdicao {

    private final String identificador;
    private final String titulo;
    private final String editora;
    private final String isbn;
    private final int ano;
    private final int paginas;
    private final int volume;
    private final long idCapa;
    private final List<String> idiomas;

    public ResultadoEdicao(String identificador, String titulo, String editora, String isbn, int ano, int paginas, int volume, long idCapa) {
        this(identificador, titulo, editora, isbn, ano, paginas, volume, idCapa, List.of());
    }

    public ResultadoEdicao(String identificador, String titulo, String editora, String isbn, int ano, int paginas, int volume, long idCapa, List<String> idiomas) {
        this.identificador = identificador;
        this.titulo = titulo;
        this.editora = editora;
        this.isbn = isbn;
        this.ano = ano;
        this.paginas = paginas;
        this.volume = volume;
        this.idCapa = idCapa;
        this.idiomas = List.copyOf(idiomas);
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getEditora() {
        return editora;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getAno() {
        return ano;
    }

    public int getPaginas() {
        return paginas;
    }

    public int getVolume() {
        return volume;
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

        if (!editora.isBlank()) {
            descricao += " - " + editora;
        }

        if (ano > 0) {
            descricao += " (" + ano + ")";
        }

        if (paginas > 0) {
            descricao += " | " + paginas + " páginas";
        }

        return descricao + " | " + getDescricaoIdiomas();
    }

    public List<String> getIdiomas() {
        return idiomas;
    }

    public boolean isEmPortugues() {
        return idiomas.contains("por");
    }

    public String getDescricaoIdiomas() {
        if (idiomas.isEmpty()) {
            return "Não informado";
        }

        List<String> nomes = new ArrayList<>();

        for (String idioma : idiomas) {
            String nome = switch (idioma) {
                case "por" -> "Português";
                case "eng" -> "Inglês";
                case "jpn" -> "Japonês";
                case "spa" -> "Espanhol";
                case "fre", "fra" -> "Francês";
                case "ita" -> "Italiano";
                case "ger", "deu" -> "Alemão";
                default -> idioma;
            };
            nomes.add(nome);
        }

        return String.join(", ", nomes);
    }
}
