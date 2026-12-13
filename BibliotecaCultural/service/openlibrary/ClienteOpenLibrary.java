
package service.openlibrary;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import com.google.gson.JsonParser;

public final class ClienteOpenLibrary {

    private static final String API = "https://openlibrary.org";
    private static final Map<String, String> cache = new LinkedHashMap<>();

    private static final HttpClient cliente = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10)).build();

    private static long ultimaConsulta;
    private static boolean consultaRealizada;

    private ClienteOpenLibrary() {
    }

    public static String buscar(String termo, String campos, int limite) throws IOException, InterruptedException {
        return buscar(termo, campos, limite, false);
    }

    public static String buscar(String termo, String campos, int limite, boolean somentePortugues) throws IOException, InterruptedException {
        if (termo == null || termo.isBlank()) {
            return "{\"docs\":[]}";
        }

        termo = termo.trim();

        String isbn = termo.replaceAll("[\\s-]", "");

        if (isbn.matches("(?:\\d{13}|\\d{9}[\\dXx])")) {
            termo = "isbn:" + isbn.toUpperCase(Locale.ROOT);
        }

        if (somentePortugues) {
            termo = "(" + termo + ") AND language:por";
        }

        String endereco = API + "/search.json?q=" + URLEncoder.encode(termo, StandardCharsets.UTF_8)
            + "&fields=" + URLEncoder.encode(campos, StandardCharsets.UTF_8)
            + "&lang=pt&limit=" + limite;

        return consultar(endereco, "docs");
    }

    public static String buscarEdicoes(String identificador) throws IOException, InterruptedException {
        if (identificador == null) {
            throw new IOException("Identificador da obra inválido.");
        }

        String codigo = identificador.trim().replaceFirst("^/works/", "");

        if (!codigo.matches("OL\\d+W")) {
            throw new IOException("Identificador da obra inválido.");
        }

        String endereco = API + "/works/" + codigo + "/editions.json?limit=100";

        return consultar(endereco, "entries");
    }

    private static synchronized String consultar(String endereco, String campo) throws IOException, InterruptedException {
        if (cache.containsKey(endereco)) {
            return cache.get(endereco);
        }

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
            .GET().build();

        aguardarLimite();

        HttpResponse<String> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());

        if (resposta.statusCode() == 429) {
            throw new IOException("Limite de pesquisas atingido. Tente novamente mais tarde.");
        }

        if (resposta.statusCode() != 200) {
            throw new IOException("Falha na consulta. HTTP " + resposta.statusCode());
        }

        String json = resposta.body();

        try {
            if (!JsonParser.parseString(json).getAsJsonObject().get(campo).isJsonArray()) {
                throw new IOException("Resposta inesperada do catálogo.");
            }
        } catch (RuntimeException ex) {
            throw new IOException("Resposta inválida do catálogo.", ex);
        }

        if (cache.size() >= 40) {
            cache.remove(cache.keySet().iterator().next());
        }

        cache.put(endereco, json);

        return json;
    }

    private static void aguardarLimite() throws InterruptedException {
        if (consultaRealizada) {
            long restante = TimeUnit.SECONDS.toNanos(1) - (System.nanoTime() - ultimaConsulta);

            if (restante > 0) {
                TimeUnit.NANOSECONDS.sleep(restante);
            }
        }

        ultimaConsulta = System.nanoTime();
        consultaRealizada = true;
    }
}
