
package service.capas;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import service.openlibrary.ClienteOpenLibrary;

public class OpenLibraryService implements ProvedorCapas {

    private static final String CAPAS = "https://covers.openlibrary.org/b/id/";
    private static final int LIMITE_RESULTADOS = 12;

    @Override
    public String getNome() {
        return "Open Library";
    }

    @Override
    public List<ResultadoCapa> pesquisar(String termo) throws IOException, InterruptedException {
        String json = ClienteOpenLibrary.buscar(termo, "title,author_name,cover_i", LIMITE_RESULTADOS);
        return List.copyOf(interpretarResposta(json));
    }

    public static List<ResultadoCapa> interpretarResposta(String json) throws IOException {
        List<ResultadoCapa> resultados = new ArrayList<>();
        Set<Long> capasEncontradas = new HashSet<>();

        try {
            JsonObject raiz = JsonParser.parseString(json).getAsJsonObject();
            JsonArray documentos = raiz.getAsJsonArray("docs");

            if (documentos == null) {
                throw new IOException("Resposta sem resultados de catálogo.");
            }

            for (JsonElement elemento : documentos) {
                if (!elemento.isJsonObject()) {
                    continue;
                }

                JsonObject obra = elemento.getAsJsonObject();

                String titulo = obterTexto(obra, "title");
                long idCapa = obterIdCapa(obra);

                if (titulo.isBlank() || idCapa <= 0 || !capasEncontradas.add(idCapa)) {
                    continue;
                }

                String autor = obterAutor(obra);
                String urlImagem = CAPAS + idCapa + "-M.jpg?default=false";

                resultados.add(new ResultadoCapa(titulo, autor, "", urlImagem, String.valueOf(idCapa), "OPEN_LIBRARY"));
            }

        } catch (RuntimeException ex) {
            throw new IOException("Resposta inválida da Open Library.", ex);
        }

        return resultados;
    }

    private static String obterTexto(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);

        if (valor == null || !valor.isJsonPrimitive()) {
            return "";
        }

        return valor.getAsString();
    }

    private static String obterAutor(JsonObject objeto) {
        JsonElement valor = objeto.get("author_name");

        if (valor == null || !valor.isJsonArray()) {
            return "Autor não informado";
        }

        List<String> autores = new ArrayList<>();

        for (JsonElement autor : valor.getAsJsonArray()) {
            if (autor.isJsonPrimitive()) {
                autores.add(autor.getAsString());
            }
        }

        return autores.isEmpty() ? "Autor não informado" : String.join(", ", autores);
    }

    private static long obterIdCapa(JsonObject objeto) {
        try {
            return Long.parseLong(obterTexto(objeto, "cover_i"));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}
