
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.MangaHQs;

import persistence.ConexaoBanco;
import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

public class TesteAtualizacaoNaoReativaMangaHQInativado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-nao-reativar-manga-",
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

                testarAtualizacaoDeMangaInativado(acervo);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE PROTECAO DE MANGA/HQ PASSARAM!"
        );
    }

    private static void testarAtualizacaoDeMangaInativado(
            AcervoService acervo
    ) {

        MangaHQs original = new MangaHQs(
            "Manga Original",
            "Autor Original",
            2023,
            1,
            "Editora Original",
            "Mangá"
        );

        MangaHQs referenciaAntiga = (MangaHQs) acervo.cadastrar(
            original
        );

        int id = referenciaAntiga.getId();

        verificar(
            id > 0,
            "O material deveria receber um ID válido."
        );

        verificar(
            referenciaAntiga.isAtivo(),
            "A referência inicial deveria estar ativa."
        );

        verificar(
            referenciaAntiga.isDisponivel(),
            "A referência inicial deveria estar disponível."
        );

        verificar(
            acervo.inativar(id),
            "A inativação deveria ser realizada."
        );

        MangaHQs inativado = (MangaHQs) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError(
                    "O material inativado deveria continuar cadastrado."
                )
            );

        verificar(
            !inativado.isAtivo(),
            "O material deveria estar inativo."
        );

        verificar(
            !inativado.isDisponivel(),
            "O material deveria estar indisponível."
        );

        // A referência antiga continua desatualizada.
        verificar(
            referenciaAntiga.isAtivo(),
            "A referência antiga deveria continuar desatualizada."
        );

        // Atualiza os dados usando a referência antiga.
        referenciaAntiga.setTitulo("Manga Atualizado");
        referenciaAntiga.setAutor("Novo Autor");
        referenciaAntiga.setAnoPublicacao(2025);
        referenciaAntiga.setVolume(5);
        referenciaAntiga.setEditora("Nova Editora");
        referenciaAntiga.setTipo("HQ");

        verificar(
            acervo.atualizar(referenciaAntiga),
            "A atualização deveria ser executada."
        );

        MangaHQs consultado = (MangaHQs) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError(
                    "O material deveria continuar cadastrado."
                )
            );

        verificar(
            !consultado.isAtivo(),
            "A atualização não deveria reativar o material."
        );

        verificar(
            !consultado.isDisponivel(),
            "A atualização não deveria disponibilizar o material."
        );

        verificar(
            "Manga Atualizado".equals(consultado.getTitulo()),
            "O novo título deveria ser persistido."
        );

        verificar(
            "Novo Autor".equals(consultado.getAutor()),
            "O novo autor deveria ser persistido."
        );

        verificar(
            consultado.getAnoPublicacao() == 2025,
            "O novo ano deveria ser persistido."
        );

        verificar(
            consultado.getVolume() == 5,
            "O novo volume deveria ser persistido."
        );

        verificar(
            "Nova Editora".equals(consultado.getEditora()),
            "A nova editora deveria ser persistida."
        );

        verificar(
            "HQ".equals(consultado.getTipo()),
            "O novo tipo deveria ser persistido."
        );

        verificar(
            consultado.getId() == id,
            "O ID original deveria ser preservado."
        );

        System.out.println("OK: mangá/HQ cadastrado.");
        System.out.println("OK: material inativado.");
        System.out.println("OK: referência antiga mantida.");
        System.out.println("OK: dados comuns atualizados.");
        System.out.println("OK: dados específicos atualizados.");
        System.out.println("OK: material permaneceu inativo.");
        System.out.println("OK: material permaneceu indisponível.");
        System.out.println("OK: ID original preservado.");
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
