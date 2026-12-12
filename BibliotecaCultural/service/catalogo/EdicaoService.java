
package service.catalogo;

import java.io.IOException;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import service.openlibrary.ClienteOpenLibrary;

public class EdicaoService {

    private static final Pattern ANO = Pattern.compile("\\b\\d{4}\\b");

    private static final Pattern VOLUME = Pattern.compile(
        "\\b(?:volume|vol\\.?|tomo)\\s*[:#.]?\\s*(\\d{1,3})\\b",
        Pattern.CASE_INSENSITIVE
    );

    public List<ResultadoEdicao> pesquisar(String identificador) throws IOException, InterruptedException {
        return pesquisar(identificador, false);
    }

    public List<ResultadoEdicao> pesquisar(String identificador, boolean somentePortugues) throws IOException, InterruptedException {
        String json = ClienteOpenLibrary.buscarEdicoes(identificador);
        return organizarEdicoes(interpretarResposta(json), somentePortugues);
    }

    public static List<ResultadoEdicao> organizarEdicoes(List<ResultadoEdicao> edicoes, boolean somentePortugues) {
        List<ResultadoEdicao> resultados = new ArrayList<>(edicoes);

        if (somentePortugues) {
            resultados.removeIf(edicao -> !edicao.isEmPortugues());
        }

        resultados.sort(java.util.Comparator.comparing(
            (ResultadoEdicao edicao) -> !edicao.isEmPortugues()));

        return resultados;
    }

    public static List<ResultadoEdicao> interpretarResposta(String json) throws IOException {
        List<ResultadoEdicao> resultados = new ArrayList<>();
        Set<String> identificadores = new HashSet<>();

        try {
            JsonObject raiz = JsonParser.parseString(json).getAsJsonObject();
            JsonArray entradas = raiz.getAsJsonArray("entries");

            if (entradas == null) {
                throw new IOException("Resposta sem dados de edições.");
            }

            for (JsonElement elemento : entradas) {
                if (!elemento.isJsonObject()) {
                    continue;
                }

                JsonObject edicao = elemento.getAsJsonObject();

                String identificador = obterTexto(edicao, "key");
                String titulo = obterTexto(edicao, "title");
                String subtitulo = obterTexto(edicao, "subtitle");

                if (identificador.isBlank() || titulo.isBlank() || !identificadores.add(identificador)) {
                    continue;
                }

                String editora = obterLista(edicao, "publishers");
                String isbn = obterPrimeiro(edicao, "isbn_13");

                if (isbn.isBlank()) {
                    isbn = obterPrimeiro(edicao, "isbn_10");
                }

                int ano = extrairAno(obterTexto(edicao, "publish_date"));
                int paginas = converterNumero(obterTexto(edicao, "number_of_pages"));
                int volume = extrairVolume(titulo + " " + subtitulo);
                long idCapa = obterIdCapa(edicao);

                resultados.add(new ResultadoEdicao(
                    identificador, titulo, editora, isbn, ano, paginas, volume, idCapa,
                    obterIdiomas(edicao)));
            }

        } catch (RuntimeException ex) {
            throw new IOException("Resposta inválida das edições.", ex);
        }

        return resultados;
    }

    private static String obterTexto(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);

        return valor == null || !valor.isJsonPrimitive() ? "" : valor.getAsString();
    }

    private static String obterPrimeiro(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);

        if (valor != null && valor.isJsonArray()) {
            for (JsonElement item : valor.getAsJsonArray()) {
                if (item.isJsonPrimitive() && !item.getAsString().isBlank()) {
                    return item.getAsString();
                }
            }
        }

        return "";
    }

    private static String obterLista(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        List<String> itens = new ArrayList<>();

        if (valor != null && valor.isJsonArray()) {
            for (JsonElement item : valor.getAsJsonArray()) {
                if (item.isJsonPrimitive() && !item.getAsString().isBlank()) {
                    itens.add(item.getAsString());
                }
            }
        }

        return String.join(", ", itens);
    }

    private static int converterNumero(String texto) {
        try {
            return Math.max(0, Integer.parseInt(texto));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static int extrairAno(String data) {
        Matcher busca = ANO.matcher(data);
        int ano = 0;

        while (busca.find()) {
            int encontrado = converterNumero(busca.group());

            if (encontrado > Year.now().getValue()) {
                return 0;
            }

            if (ano != 0 && ano != encontrado) {
                return 0;
            }

            ano = encontrado;
        }

        return ano;
    }

    public static int extrairVolume(String titulo) {
        Matcher busca = VOLUME.matcher(titulo);

        if (busca.find()) {
            int volume = converterNumero(busca.group(1));

            return busca.find() ? 0 : volume;
        }

        return 0;
    }

    private static long obterIdCapa(JsonObject edicao) {
        JsonElement valor = edicao.get("covers");

        if (valor != null && valor.isJsonArray()) {
            for (JsonElement capa : valor.getAsJsonArray()) {
                try {
                    long id = Long.parseLong(capa.getAsString());

                    if (id > 0) {
                        return id;
                    }
                } catch (RuntimeException ex) {
                    continue;
                }
            }
        }

        return 0;
    }

    private static List<String> obterIdiomas(JsonObject edicao) {
        List<String> idiomas = new ArrayList<>();
        JsonElement valor = edicao.get("languages");

        if (valor == null || !valor.isJsonArray()) {
            return idiomas;
        }

        for (JsonElement elemento : valor.getAsJsonArray()) {
            if (!elemento.isJsonObject()) {
                continue;
            }

            String codigo = obterTexto(elemento.getAsJsonObject(), "key");
            codigo = codigo.replaceFirst("^/languages/", "");

            if (codigo.matches("[a-z]{3}") && !idiomas.contains(codigo)) {
                idiomas.add(codigo);
            }
        }

        return idiomas;
    }
}
