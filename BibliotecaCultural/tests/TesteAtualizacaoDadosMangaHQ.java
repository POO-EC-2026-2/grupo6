
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.ItemAcervo;
import model.MangaHQs;

import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;

import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

public class TesteAtualizacaoDadosMangaHQ {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-manga-hq-",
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

                testarAtualizacao(
                    acervo,
                    banco.getGerenciadorTransacao()
                );
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ATUALIZACAO DE MANGA/HQ PASSARAM!"
        );
    }

    private static void testarAtualizacao(
            AcervoService acervo,
            GerenciadorTransacao transacao
    ) {

        MangaHQs original = new MangaHQs(
            "Manga Original",
            "Autor Original",
            2023,
            1,
            "Editora Original",
            "Mangá"
        );

        ItemAcervo cadastrado = acervo.cadastrar(original);

        int idOriginal = cadastrado.getId();

        verificar(
            idOriginal > 0,
            "O mangá/HQ deveria receber um ID do banco."
        );

        MangaHQs atualizado = (MangaHQs) acervo.buscarPorId(
            idOriginal
        ).orElseThrow(() ->
            new AssertionError("Mangá/HQ cadastrado não encontrado.")
        );

        atualizado.setTitulo("Manga Atualizado");
        atualizado.setAutor("Autor Atualizado");
        atualizado.setAnoPublicacao(2025);
        atualizado.setVolume(8);
        atualizado.setEditora("Editora Atualizada");
        atualizado.setTipo("HQ");

        verificar(
            acervo.atualizar(atualizado),
            "A atualização deveria ser realizada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A atualização deveria encerrar sua transação."
        );

        MangaHQs consultado = (MangaHQs) acervo.buscarPorId(
            idOriginal
        ).orElseThrow(() ->
            new AssertionError("Mangá/HQ atualizado não encontrado.")
        );

        verificar(
            consultado.getId() == idOriginal,
            "O ID original deveria ser preservado."
        );

        verificar(
            "Manga Atualizado".equals(consultado.getTitulo()),
            "O título atualizado deveria ser persistido."
        );

        verificar(
            "Autor Atualizado".equals(consultado.getAutor()),
            "O autor atualizado deveria ser persistido."
        );

        verificar(
            consultado.getAnoPublicacao() == 2025,
            "O ano atualizado deveria ser persistido."
        );

        verificar(
            consultado.getVolume() == 8,
            "O volume atualizado deveria ser persistido."
        );

        verificar(
            "Editora Atualizada".equals(consultado.getEditora()),
            "A editora atualizada deveria ser persistida."
        );

        verificar(
            "HQ".equals(consultado.getTipo()),
            "O tipo atualizado deveria ser persistido."
        );

        verificar(
            consultado.isAtivo(),
            "O mangá/HQ deveria continuar ativo."
        );

        verificar(
            consultado.isDisponivel(),
            "O mangá/HQ deveria continuar disponível."
        );

        verificar(
            acervo.listarDisponiveis().stream()
                .anyMatch(item -> item.getId() == idOriginal),
            "O material deveria aparecer na lista de disponíveis."
        );

        System.out.println("OK: ID original preservado.");
        System.out.println("OK: título, autor e ano atualizados.");
        System.out.println("OK: volume, editora e tipo atualizados.");
        System.out.println("OK: material permaneceu ativo.");
        System.out.println("OK: material permaneceu disponível.");
        System.out.println("OK: material aparece na lista de disponíveis.");
        System.out.println("OK: transação encerrada corretamente.");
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
