
package tests;

import java.io.IOException;
import java.util.List;
import service.catalogo.CatalogoService;
import service.catalogo.EdicaoService;
import service.catalogo.ResultadoObra;
import service.catalogo.ResultadoEdicao;

public class TesteEdicoes {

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

        String json = "{\"entries\":["
            + "{\"key\":\"/books/OL1M\",\"title\":\"Naruto Vol. 1\",\"publishers\":[\"Editora Exemplo\"],"
            + "\"isbn_13\":[\"9781234567897\"],\"publish_date\":\"March 2007\",\"number_of_pages\":192,\"covers\":[123]},"
            + "{\"key\":\"/books/OL2M\",\"title\":\"Obra sem dados\"},"
            + "{\"key\":\"/books/OL1M\",\"title\":\"Duplicada\"}"
            + "]}";

        List<ResultadoEdicao> resultados = EdicaoService.interpretarResposta(json);

        ResultadoEdicao edicao = resultados.get(0);

        conferir(resultados.size() == 2, "Edições sem duplicidade");
        conferir(edicao.getTitulo().equals("Naruto Vol. 1"), "Título da edição");
        conferir(edicao.getEditora().equals("Editora Exemplo"), "Editora");
        conferir(edicao.getIsbn().equals("9781234567897"), "ISBN");
        conferir(edicao.getAno() == 2007, "Ano da edição");
        conferir(edicao.getPaginas() == 192, "Número de páginas");
        conferir(edicao.getVolume() == 1, "Volume");
        conferir(edicao.possuiCapa(), "Identificação da capa");
        conferir(edicao.getIdCapa() == 123, "Código da capa");
        conferir(resultados.get(1).getIsbn().isEmpty(), "ISBN ausente");
        conferir(resultados.get(1).getPaginas() == 0, "Páginas ausentes");
        conferir(resultados.get(1).getAno() == 0, "Ano ausente");
        conferir(EdicaoService.extrairVolume("One Piece Volume 32") == 32, "Volume por extenso");
        conferir(EdicaoService.extrairVolume("Watchmen 1986") == 0, "Ano não confundido com volume");
        conferir(EdicaoService.extrairVolume("Naruto 01") == 0, "Número sem identificação ignorado");
        conferir(EdicaoService.interpretarResposta("{\"entries\":[]}").isEmpty(), "Lista vazia");

        boolean rejeitou = false;

        try {
            EdicaoService.interpretarResposta("JSON inválido");
        } catch (IOException ex) {
            rejeitou = true;
        }

        conferir(rejeitou, "JSON inválido tratado");

        System.out.println("--------------------------");
        System.out.println(total + " testes aprovados.");
    }

    public static void testarOnline(String termo) throws IOException, InterruptedException {
        CatalogoService catalogo = new CatalogoService();
        EdicaoService servico = new EdicaoService();

        List<ResultadoObra> obras = catalogo.pesquisar(termo);

        if (obras.isEmpty()) {
            System.out.println("Nenhuma obra encontrada.");
            return;
        }

        ResultadoObra obra = obras.get(0);

        System.out.println("Obra: " + obra.getTitulo());
        System.out.println("Identificador: " + obra.getIdentificador());
        System.out.println("--------------------------");

        List<ResultadoEdicao> edicoes = servico.pesquisar(obra.getIdentificador());

        for (ResultadoEdicao edicao : edicoes) {
            System.out.println("Título: " + edicao.getTitulo());
            System.out.println("Editora: " + edicao.getEditora());
            System.out.println("ISBN: " + edicao.getIsbn());
            System.out.println("Ano: " + edicao.getAno());
            System.out.println("Páginas: " + edicao.getPaginas());
            System.out.println("Volume: " + edicao.getVolume());
            System.out.println("Capa: " + edicao.getUrlCapa());
            System.out.println("--------------------------");
        }

        System.out.println("Edições encontradas: " + edicoes.size());
    }
}
