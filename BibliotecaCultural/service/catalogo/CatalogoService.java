package service.catalogo;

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

public class CatalogoService {

    private static final String CAMPOS = "key,title,author_name,first_publish_year,cover_i";
    private static final int LIMITE_RESULTADOS = 30;

    public List<ResultadoObra> pesquisar(String termo) throws IOException, InterruptedException {
        return pesquisar(termo, false);
    }

    public List<ResultadoObra> pesquisar(String termo, boolean somentePortugues) throws IOException, InterruptedException {
        String json = ClienteOpenLibrary.buscar(termo, CAMPOS, LIMITE_RESULTADOS, somentePortugues);
        return interpretarResposta(json);
    }

    public static List<ResultadoObra> interpretarResposta(String json) throws IOException {
        List<ResultadoObra> resultados = new ArrayList<>();
        Set<String> identificadores = new HashSet<>();

        try {
            JsonObject raiz = JsonParser.parseString(json).getAsJsonObject();
            JsonArray documentos = raiz.getAsJsonArray("docs");

            if (documentos == null) {
                throw new IOException("Resposta sem dados de catálogo.");
            }

            for (JsonElement elemento : documentos) {
                if (!elemento.isJsonObject()) {
                    continue;
                }

                JsonObject obra = elemento.getAsJsonObject();

                String identificador = obterTexto(obra, "key");
                String titulo = obterTexto(obra, "title");

                if (identificador.isBlank() || titulo.isBlank() || !identificadores.add(identificador)) {
                    continue;
                }

                String autor = obterAutores(obra);
                int ano = obterAno(obra);
                long idCapa = obterNumero(obra, "cover_i");

                resultados.add(new ResultadoObra(identificador, titulo, autor, ano, idCapa));
            }

        } catch (RuntimeException ex) {
            throw new IOException("Resposta inválida do catálogo.", ex);
        }

        return resultados;
    }

    private static String obterTexto(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);

        return valor == null || !valor.isJsonPrimitive() ? "" : valor.getAsString();
    }

    private static long obterNumero(JsonObject objeto, String campo) {
        try {
            return Long.parseLong(obterTexto(objeto, campo));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static int obterAno(JsonObject objeto) {
        long ano = obterNumero(objeto, "first_publish_year");

        return ano > 0 && ano <= Integer.MAX_VALUE ? (int) ano : 0;
    }

    private static String obterAutores(JsonObject objeto) {
        JsonElement valor = objeto.get("author_name");

        if (valor == null || !valor.isJsonArray()) {
            return "";
        }

        List<String> autores = new ArrayList<>();

        for (JsonElement autor : valor.getAsJsonArray()) {
            if (autor.isJsonPrimitive() && !autor.getAsString().isBlank()) {
                autores.add(autor.getAsString());
            }
        }

        return String.join(", ", autores);
    }
}
