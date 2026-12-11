package tests;

import java.io.IOException;
import java.util.List;
import service.capas.OpenLibraryService;
import service.capas.ProvedorCapas;
import service.capas.ResultadoCapa;

public class TesteOpenLibrary {

    private static int total;

    private static void conferir(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError(descricao);
        }

        total++;
        System.out.println("[OK] " + descricao);
    }

    public static void main(String[] args) throws IOException {
        total = 0;

        String json = "{\"docs\":["
            + "{\"title\":\"Dom Casmurro\",\"author_name\":[\"Machado de Assis\"],\"cover_i\":123},"
            + "{\"title\":\"Sem capa\"},"
            + "{\"title\":\"Capa duplicada\",\"cover_i\":123},"
            + "{\"title\":\"Autor desconhecido\",\"cover_i\":456}"
            + "]}";

        List<ResultadoCapa> resultados = OpenLibraryService.interpretarResposta(json);

        conferir(resultados.size() == 2, "Quantidade de resultados válidos");
        conferir(resultados.get(0).getTitulo().equals("Dom Casmurro"), "Leitura do título");
        conferir(resultados.get(0).getAutor().equals("Machado de Assis"), "Leitura do autor");
        conferir(resultados.get(0).getIdentificadorExterno().equals("123"), "Identificador da capa");
        conferir(resultados.get(0).getUrlImagem().contains("/123-M.jpg"), "Construção da URL");
        conferir(resultados.get(0).getOrigem().equals("OPEN_LIBRARY"), "Origem da capa");
        conferir(resultados.get(0).getIsbn().isEmpty(), "ISBN não inventado");
        conferir(resultados.get(1).getAutor().equals("Autor não informado"), "Autor ausente tratado");

        List<ResultadoCapa> vazios = OpenLibraryService.interpretarResposta("{\"docs\":[]}");

        conferir(vazios.isEmpty(), "Pesquisa sem resultados");

        boolean rejeitou = false;

        try {
            OpenLibraryService.interpretarResposta("Resposta inválida");
        } catch (IOException ex) {
            rejeitou = true;
        }

        conferir(rejeitou, "JSON inválido tratado");

        System.out.println("--------------------------");
        System.out.println(total + " testes aprovados.");
    }

    public static void testarOnline() throws IOException, InterruptedException {
        ProvedorCapas provedor = new OpenLibraryService();

        System.out.println("THEORIA - PESQUISA ONLINE");
        System.out.println("Provedor: " + provedor.getNome());
        System.out.println("--------------------------");

        List<ResultadoCapa> resultados = provedor.pesquisar("Dom Casmurro");

        for (ResultadoCapa resultado : resultados) {
            System.out.println("Título: " + resultado.getTitulo());
            System.out.println("Autor: " + resultado.getAutor());
            System.out.println("Capa: " + resultado.getUrlImagem());
            System.out.println("Origem: " + resultado.getOrigem());
            System.out.println("--------------------------");
        }

        System.out.println("Resultados encontrados: " + resultados.size());
    }
}
