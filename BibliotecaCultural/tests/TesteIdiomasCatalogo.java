package tests;

import java.io.IOException;
import java.util.List;
import service.catalogo.EdicaoService;
import service.catalogo.ResultadoEdicao;

public class TesteIdiomasCatalogo {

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
            + "{\"key\":\"/books/OL1M\",\"title\":\"Edicao A\","
            + "\"languages\":[{\"key\":\"/languages/eng\"}]},"
            + "{\"key\":\"/books/OL2M\",\"title\":\"Edicao B\","
            + "\"languages\":[{\"key\":\"/languages/por\"}]},"
            + "{\"key\":\"/books/OL3M\",\"title\":\"Edicao C\"},"
            + "{\"key\":\"/books/OL4M\",\"title\":\"Edicao D\","
            + "\"languages\":[{\"key\":\"/languages/por\"},{\"key\":\"/languages/jpn\"}]}"
            + "]}";

        List<ResultadoEdicao> edicoes = EdicaoService.interpretarResposta(json);
        conferir(edicoes.size() == 4, "Interpretacao das quatro edicoes");
        conferir(!edicoes.get(0).isEmPortugues(), "Edicao em ingles identificada");
        conferir(edicoes.get(1).isEmPortugues(), "Edicao em portugues identificada");
        conferir(edicoes.get(2).getIdiomas().isEmpty(), "Idioma ausente tratado");
        conferir(edicoes.get(3).getIdiomas().size() == 2, "Edicao multilingue");

        List<ResultadoEdicao> ordenadas = EdicaoService.organizarEdicoes(edicoes, false);
        conferir(ordenadas.size() == 4, "Outros idiomas preservados");
        conferir(ordenadas.get(0).isEmPortugues(), "Portugues priorizado");
        conferir(ordenadas.get(1).isEmPortugues(), "Segunda edicao em portugues priorizada");

        List<ResultadoEdicao> filtradas = EdicaoService.organizarEdicoes(edicoes, true);
        conferir(filtradas.size() == 2, "Filtro exclusivo de portugues");
        conferir(filtradas.stream().allMatch(ResultadoEdicao::isEmPortugues),
            "Nenhuma edicao de outro idioma no filtro");
        conferir(edicoes.size() == 4, "Lista original preservada");
        System.out.println(total + " testes aprovados.");
    }
}
