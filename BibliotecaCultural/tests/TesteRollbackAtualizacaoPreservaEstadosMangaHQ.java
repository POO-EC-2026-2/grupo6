
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;

import exception.RepositorioException;

import model.MangaHQs;

import persistence.ConexaoBanco;
import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

public class TesteRollbackAtualizacaoPreservaEstadosMangaHQ {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-rollback-estados-manga-",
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

                testarRollback(banco, acervo, repositorio);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ROLLBACK DOS ESTADOS DE MANGA/HQ PASSARAM!"
        );
    }

    private static void testarRollback(
            ConexaoBanco banco,
            AcervoService acervo,
            AcervoRepositoryORMLite repositorio
    ) throws Exception {

        MangaHQs original = new MangaHQs(
            "Manga Original",
            "Autor Original",
            2022,
            1,
            "Editora Original",
            "Mangá"
        );

        MangaHQs cadastrado = (MangaHQs) acervo.cadastrar(original);
        int id = cadastrado.getId();

        verificar(id > 0, "O mangá/HQ deveria receber um ID.");

        MangaHQs material = (MangaHQs) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError("Material não encontrado.")
            );

        verificar(
            repositorio.atualizarDisponibilidade(material.getId(), false),
            "Não foi possível configurar o material como indisponível."
        );

        MangaHQs antesDaFalha = (MangaHQs) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError("Material não encontrado.")
            );

        verificar(
            antesDaFalha.isAtivo(),
            "O material deveria estar ativo antes da falha."
        );

        verificar(
            !antesDaFalha.isDisponivel(),
            "O material deveria estar indisponível antes da falha."
        );

        antesDaFalha.setTitulo("Titulo Alterado");
        antesDaFalha.setAutor("Autor Alterado");
        antesDaFalha.setAnoPublicacao(2025);
        antesDaFalha.setVolume(9);
        antesDaFalha.setEditora("Editora Alterada");
        antesDaFalha.setTipo("HQ");

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            acervo.atualizar(antesDaFalha);

        } catch (RepositorioException erro) {
            falhaDetectada = true;

            System.out.println(
                "OK: falha na atualização específica detectada."
            );

        } finally {
            removerFalhaSimulada(banco);
        }

        verificar(
            falhaDetectada,
            "A falha simulada deveria ser detectada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada após rollback."
        );

        MangaHQs preservado = (MangaHQs) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError("Material deveria continuar cadastrado.")
            );

        verificar(
            "Manga Original".equals(preservado.getTitulo()),
            "O título original deveria ser preservado."
        );

        verificar(
            "Autor Original".equals(preservado.getAutor()),
            "O autor original deveria ser preservado."
        );

        verificar(
            preservado.getAnoPublicacao() == 2022,
            "O ano original deveria ser preservado."
        );

        verificar(
            preservado.getVolume() == 1,
            "O volume original deveria ser preservado."
        );

        verificar(
            "Editora Original".equals(preservado.getEditora()),
            "A editora original deveria ser preservada."
        );

        verificar(
            "Mangá".equals(preservado.getTipo()),
            "O tipo original deveria ser preservado."
        );

        verificar(
            preservado.isAtivo(),
            "O material deveria continuar ativo."
        );

        verificar(
            !preservado.isDisponivel(),
            "O material deveria continuar indisponível."
        );

        System.out.println("OK: dados comuns preservados.");
        System.out.println("OK: dados específicos preservados.");
        System.out.println("OK: material permaneceu ativo.");
        System.out.println("OK: material permaneceu indisponível.");
        System.out.println("OK: transação encerrada após rollback.");
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_rollback_estados_manga "
            + "BEFORE UPDATE ON manga_hq "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada na atualizacao de manga_hq'); "
            + "END;";

        try (Statement statement =
                banco.getConexaoJdbc().createStatement()) {
            statement.execute(sql);
        }
    }

    private static void removerFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        try (Statement statement =
                banco.getConexaoJdbc().createStatement()) {
            statement.execute(
                "DROP TRIGGER IF EXISTS falha_rollback_estados_manga"
            );
        }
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
