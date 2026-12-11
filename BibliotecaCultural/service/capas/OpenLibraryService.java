package service.capas;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class OpenLibraryService implements ProvedorCapas {

    private static final String API = "https://openlibrary.org/search.json";
    private static final String CAPAS = "https://covers.openlibrary.org/b/id/";
    private static final int LIMITE_RESULTADOS = 12;

    private static long ultimaConsulta;
    private static boolean consultaRealizada;

    private final Map<String, List<ResultadoCapa>> cache = new LinkedHashMap<>();

    private final HttpClient cliente = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();

    @Override
    public String getNome() {
        return "Open Library";
    }

    @Override
    public synchronized List<ResultadoCapa> pesquisar(String termo) throws IOException, InterruptedException {
        if (termo == null || termo.trim().isEmpty()) {
            return List.of();
        }

        termo = termo.trim();

        String normalizado = termo.replaceAll("[\\s-]", "");

        if (normalizado.matches("(?:\\d{13}|\\d{9}[\\dXx])")) {
            termo = "isbn:" + normalizado.toUpperCase(Locale.ROOT);
        }

        if (cache.containsKey(termo)) {
            return cache.get(termo);
        }

        String consulta = URLEncoder.encode(termo, StandardCharsets.UTF_8);

        String endereco = API + "?q=" + consulta
            + "&fields=title,author_name,cover_i"
            + "&lang=pt&limit=" + LIMITE_RESULTADOS;

        String contato = System.getProperty("theoria.contato", "").trim();
        String agente = "Theoria/0.2 (Projeto academico UFG)";

        if (!contato.isEmpty()) {
            agente += " " + contato;
        }

        HttpRequest requisicao = HttpRequest.newBuilder()
            .uri(URI.create(endereco))
            .timeout(Duration.ofSeconds(15))
            .header("Accept", "application/json")
            .header("User-Agent", agente)
            .GET()
            .build();

        aguardarLimite();

        HttpResponse<String> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());

        if (resposta.statusCode() == 429) {
            throw new IOException("Limite de pesquisas atingido. Tente novamente mais tarde.");
        }

        if (resposta.statusCode() != 200) {
            throw new IOException("Falha na consulta. HTTP " + resposta.statusCode());
        }

        List<ResultadoCapa> resultados = List.copyOf(interpretarResposta(resposta.body()));

        if (cache.size() >= 20) {
            cache.remove(cache.keySet().iterator().next());
        }

        cache.put(termo, resultados);

        return resultados;
    }

    private static synchronized void aguardarLimite() throws InterruptedException {
        if (consultaRealizada) {
            long restante = TimeUnit.SECONDS.toNanos(1) - (System.nanoTime() - ultimaConsulta);

            if (restante > 0) {
                TimeUnit.NANOSECONDS.sleep(restante);
            }
        }

        ultimaConsulta = System.nanoTime();
        consultaRealizada = true;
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
