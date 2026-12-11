
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;

import exception.RepositorioException;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;

import service.acervo.AcervoService;

/**
 * Testa o rollback do cadastro de materiais compostos.
 *
 * Verifica se a inserção na tabela material é desfeita
 * quando ocorre uma falha na inserção da tabela específica
 * de livros ou mangás/HQs.
 */
public class TesteTransacaoCadastroMaterial {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-cadastro-material-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService acervo = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarRollbackLivro(banco, acervo);
                testarRollbackMangaHQ(banco, acervo);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE ROLLBACK DO CADASTRO "
                + "DE MATERIAIS PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackLivro(
            ConexaoBanco banco,
            AcervoService acervo
    ) throws Exception {

        Livro livro = new Livro(
            "Livro Teste Rollback Material",
            "Autor de Teste",
            2020,
            "9780000000444",
            200
        );

        criarFalhaSimulada(
            banco,
            "livro",
            "falha_cadastro_livro"
        );

        boolean falhaDetectada = false;

        try {
            acervo.cadastrar(livro);

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha na inserção da tabela livro detectada."
            );

        } finally {
            removerFalhaSimulada(
                banco,
                "falha_cadastro_livro"
            );
        }

        verificar(
            falhaDetectada,
            "A falha no cadastro do livro deveria ser detectada."
        );

        verificarRollback(
            banco,
            "livro",
            "Livro"
        );
    }

    private static void testarRollbackMangaHQ(
            ConexaoBanco banco,
            AcervoService acervo
    ) throws Exception {

        MangaHQs manga = new MangaHQs(
            "Mangá Teste Rollback Material",
            "Autor de Teste",
            2020,
            1,
            "Editora Teste",
            "Mangá"
        );

        criarFalhaSimulada(
            banco,
            "manga_hq",
            "falha_cadastro_manga"
        );

        boolean falhaDetectada = false;

        try {
            acervo.cadastrar(manga);

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha na inserção da tabela manga_hq detectada."
            );

        } finally {
            removerFalhaSimulada(
                banco,
                "falha_cadastro_manga"
            );
        }

        verificar(
            falhaDetectada,
            "A falha no cadastro do mangá deveria ser detectada."
        );

        verificarRollback(
            banco,
            "manga_hq",
            "Mangá/HQ"
        );
    }

    private static void verificarRollback(
            ConexaoBanco banco,
            String tabelaEspecifica,
            String descricao
    ) throws Exception {

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada após o rollback."
        );

        verificar(
            contarRegistros(banco, "material") == 0,
            "O registro principal deveria ter sido desfeito."
        );

        verificar(
            contarRegistros(banco, tabelaEspecifica) == 0,
            "O registro específico não deveria ter sido persistido."
        );

        System.out.println(
            "OK: registro principal de " + descricao + " desfeito."
        );

        System.out.println(
            "OK: tabela específica de " + descricao + " permaneceu vazia."
        );

        System.out.println(
            "OK: transação encerrada após rollback."
        );
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco,
            String tabela,
            String nomeTrigger
    ) throws Exception {

        String sql =
            "CREATE TRIGGER " + nomeTrigger
            + " BEFORE INSERT ON " + tabela
            + " BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante cadastro de material'); "
            + "END;";

        try (Statement statement =
                banco.getConexaoJdbc().createStatement()) {

            statement.execute(sql);
        }
    }

    private static void removerFalhaSimulada(
            ConexaoBanco banco,
            String nomeTrigger
    ) throws Exception {

        try (Statement statement =
                banco.getConexaoJdbc().createStatement()) {

            statement.execute(
                "DROP TRIGGER IF EXISTS " + nomeTrigger
            );
        }
    }

    private static int contarRegistros(
            ConexaoBanco banco,
            String tabela
    ) throws Exception {

        String sql =
            "SELECT COUNT(*) FROM " + tabela;

        try (Statement statement =
                banco.getConexaoJdbc().createStatement();
             ResultSet resultado = statement.executeQuery(sql)) {

            resultado.next();

            return resultado.getInt(1);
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
