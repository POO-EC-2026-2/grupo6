
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

import persistence.ConexaoBanco;
import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

public class TesteAtualizacaoImpedeTrocaTipoMaterial {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-troca-tipo-material-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService acervo = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarLivroParaMangaHQ(acervo);
                testarMangaHQParaLivro(acervo);

                verificar(
                    !banco.getGerenciadorTransacao()
                        .isTransacaoAtiva(),
                    "Não deveria existir transação aberta."
                );
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE PROTECAO DO TIPO DE MATERIAL PASSARAM!"
        );
    }

    private static void testarLivroParaMangaHQ(
            AcervoService acervo
    ) {

        Livro livro = (Livro) acervo.cadastrar(
            new Livro(
                "Livro Original",
                "Autor Original",
                2023,
                "9780000000911",
                250
            )
        );

        MangaHQs tentativa = new MangaHQs(
            livro.getId(),
            "Tentativa de Conversao",
            "Outro Autor",
            2024,
            true,
            true,
            null,
            1,
            "Editora",
            "Mangá"
        );

        esperarErroDeTipo(
            acervo,
            tentativa,
            "Livro não deveria ser convertido em mangá/HQ."
        );

        Livro consultado = (Livro) acervo.buscarPorId(
            livro.getId()
        ).orElseThrow(() ->
            new AssertionError("O livro original deveria existir.")
        );

        verificar(
            "Livro Original".equals(consultado.getTitulo()),
            "O título original do livro deveria ser preservado."
        );

        verificar(
            "9780000000911".equals(consultado.getIsbn()),
            "O ISBN original deveria ser preservado."
        );

        verificar(
            consultado.getNumeroPaginas() == 250,
            "A quantidade original de páginas deveria ser preservada."
        );

        System.out.println(
            "OK: conversão de Livro para Mangá/HQ bloqueada."
        );

        System.out.println(
            "OK: dados originais do livro preservados."
        );
    }

    private static void testarMangaHQParaLivro(
            AcervoService acervo
    ) {

        MangaHQs manga = (MangaHQs) acervo.cadastrar(
            new MangaHQs(
                "Manga Original",
                "Autor Original",
                2023,
                2,
                "Editora Original",
                "Mangá"
            )
        );

        Livro tentativa = new Livro(
            manga.getId(),
            "Tentativa de Conversao",
            "Outro Autor",
            2024,
            true,
            true,
            null,
            "9780000000912",
            300
        );

        esperarErroDeTipo(
            acervo,
            tentativa,
            "Mangá/HQ não deveria ser convertido em livro."
        );

        MangaHQs consultado = (MangaHQs) acervo.buscarPorId(
            manga.getId()
        ).orElseThrow(() ->
            new AssertionError("O mangá original deveria existir.")
        );

        verificar(
            "Manga Original".equals(consultado.getTitulo()),
            "O título original deveria ser preservado."
        );

        verificar(
            consultado.getVolume() == 2,
            "O volume original deveria ser preservado."
        );

        verificar(
            "Editora Original".equals(consultado.getEditora()),
            "A editora original deveria ser preservada."
        );

        verificar(
            "Mangá".equals(consultado.getTipo()),
            "O tipo original deveria ser preservado."
        );

        System.out.println(
            "OK: conversão de Mangá/HQ para Livro bloqueada."
        );

        System.out.println(
            "OK: dados originais do mangá/HQ preservados."
        );
    }

    private static void esperarErroDeTipo(
            AcervoService acervo,
            ItemAcervo tentativa,
            String mensagem
    ) {

        boolean erroEsperado = false;

        try {
            acervo.atualizar(tentativa);
        } catch (IllegalArgumentException e) {
            erroEsperado = true;
        }

        verificar(
            erroEsperado,
            mensagem
        );
    }

    private static void verificar(
            boolean condicao,
            String mensagem
    ) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
