
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;

import exception.RepositorioException;

import model.ItemAcervo;
import model.Livro;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;

import service.acervo.AcervoService;

/**
 * Testa o rollback durante a inativação de materiais.
 *
 * Verifica se uma falha na atualização do material
 * preserva seu estado anterior e seu histórico.
 */
public class TesteTransacaoInativacaoMaterial {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-inativacao-material-",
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

                testarRollbackInativacao(banco, acervo);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE ROLLBACK DA "
                + "INATIVACAO DE MATERIAL PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackInativacao(
            ConexaoBanco banco,
            AcervoService acervo
    ) throws Exception {

        Livro livro = new Livro(
            "Livro Teste Rollback Inativacao",
            "Autor de Teste",
            2020,
            "9780000000555",
            250
        );

        ItemAcervo livroSalvo = acervo.cadastrar(livro);

        int id = livroSalvo.getId();

        verificar(
            id > 0,
            "O livro deveria ter sido cadastrado."
        );

        verificar(
            livroSalvo.isAtivo(),
            "O livro deveria iniciar ativo."
        );

        verificar(
            livroSalvo.isDisponivel(),
            "O livro deveria iniciar disponível."
        );

        verificar(
            contarRegistros(banco, "material") == 1,
            "Deveria existir um registro principal."
        );

        verificar(
            contarRegistros(banco, "livro") == 1,
            "Deveria existir um registro específico."
        );

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            acervo.inativar(id);

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha durante a inativação detectada."
            );

        } finally {
            removerFalhaSimulada(banco);
        }

        verificar(
            falhaDetectada,
            "A falha durante a inativação deveria ser detectada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada após rollback."
        );

        verificar(
            contarRegistros(banco, "material") == 1,
            "O registro principal deveria ser preservado."
        );

        verificar(
            contarRegistros(banco, "livro") == 1,
            "O registro específico deveria ser preservado."
        );

        verificarEstadoOriginal(banco, id);

        ItemAcervo materialPreservado =
            acervo.buscarPorId(id)
                .orElseThrow(() ->
                    new AssertionError(
                        "O material não deveria ter sido apagado."
                    )
                );

        verificar(
            materialPreservado.isAtivo(),
            "O material deveria continuar ativo."
        );

        verificar(
            materialPreservado.isDisponivel(),
            "O material deveria continuar disponível."
        );

        verificar(
            materialPreservado instanceof Livro,
            "O material deveria continuar sendo um livro."
        );

        verificar(
            "9780000000555".equals(
                ((Livro) materialPreservado).getIsbn()
            ),
            "O ISBN deveria ser preservado."
        );

        System.out.println(
            "OK: registro principal preservado."
        );

        System.out.println(
            "OK: registro específico preservado."
        );

        System.out.println(
            "OK: material continua ativo e disponível."
        );

        System.out.println(
            "OK: dados específicos do livro preservados."
        );

        System.out.println(
            "OK: transação encerrada após rollback."
        );
    }

    private static void verificarEstadoOriginal(
            ConexaoBanco banco,
            int id
    ) throws Exception {

        String sql =
            "SELECT ativo, disponivel "
            + "FROM material WHERE id = " + id;

        try (Statement statement =
                banco.getConexaoJdbc().createStatement();
             ResultSet resultado = statement.executeQuery(sql)) {

            verificar(
                resultado.next(),
                "O registro do material deveria existir."
            );

            verificar(
                resultado.getInt("ativo") == 1,
                "O campo ativo deveria permanecer verdadeiro."
            );

            verificar(
                resultado.getInt("disponivel") == 1,
                "O campo disponivel deveria permanecer verdadeiro."
            );
        }
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_inativacao_material "
            + "BEFORE UPDATE ON material "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante inativacao'); "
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
                "DROP TRIGGER IF EXISTS falha_inativacao_material"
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
