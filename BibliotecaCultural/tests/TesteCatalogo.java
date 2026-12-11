
package tests;

import java.io.IOException;
import java.util.List;
import service.catalogo.CatalogoService;
import service.catalogo.ResultadoObra;

public class TesteCatalogo {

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
            + "{\"key\":\"/works/OL1W\",\"title\":\"Dom Casmurro\",\"author_name\":[\"Machado de Assis\"],\"first_publish_year\":1899,\"cover_i\":123},"
            + "{\"key\":\"/works/OL2W\",\"title\":\"Obra sem capa\"},"
            + "{\"key\":\"/works/OL1W\",\"title\":\"Obra duplicada\"}"
            + "]}";

        List<ResultadoObra> resultados = CatalogoService.interpretarResposta(json);

        conferir(resultados.size() == 2, "Resultados sem duplicidade");
        conferir(resultados.get(0).getTitulo().equals("Dom Casmurro"), "Título");
        conferir(resultados.get(0).getAutor().equals("Machado de Assis"), "Autor");
        conferir(resultados.get(0).getAnoOriginal() == 1899, "Ano original");
        conferir(resultados.get(0).possuiCapa(), "Identificação de capa");
        conferir(!resultados.get(1).possuiCapa(), "Obra sem capa aceita");
        conferir(resultados.get(1).getAutor().isEmpty(), "Autor ausente tratado");
        conferir(resultados.get(1).getAnoOriginal() == 0, "Ano ausente tratado");
        conferir(CatalogoService.interpretarResposta("{\"docs\":[]}").isEmpty(), "Catálogo vazio");

        boolean rejeitou = false;

        try {
            CatalogoService.interpretarResposta("JSON inválido");
        } catch (IOException ex) {
            rejeitou = true;
        }

        conferir(rejeitou, "JSON inválido tratado");

        System.out.println("--------------------------");
        System.out.println(total + " testes aprovados.");
    }

    public static void testarOnline(String termo) throws IOException, InterruptedException {
        CatalogoService catalogo = new CatalogoService();

        List<ResultadoObra> resultados = catalogo.pesquisar(termo);

        for (ResultadoObra obra : resultados) {
            System.out.println(obra);
            System.out.println("Identificador: " + obra.getIdentificador());
            System.out.println("Possui capa: " + obra.possuiCapa());
            System.out.println("--------------------------");
        }

        System.out.println("Resultados encontrados: " + resultados.size());
    }
}
