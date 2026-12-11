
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

public class TesteTransacaoFalhaInativacaoMaterial {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {
        Path arquivo = Files.createTempFile(
            "theoria-falha-inativacao-", ".db"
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

                testarRollback(banco, acervo);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println(
            "TODOS OS TESTES DE ROLLBACK DA INATIVACAO PASSARAM!"
        );
    }

    private static void testarRollback(
            ConexaoBanco banco,
            AcervoService acervo
    ) throws Exception {

        Livro livro = new Livro(
            "Livro para Inativar",
            "Autor Original",
            2021,
            "9780000000111",
            180
        );

        int id = acervo.cadastrar(livro).getId();

        criarFalha(banco);

        boolean falhaDetectada = false;

        try {
            acervo.inativar(id);
        } catch (RepositorioException erro) {
            falhaDetectada = true;
            System.out.println("OK: falha de inativação detectada.");
        } finally {
            removerFalha(banco);
        }

        verificar(falhaDetectada, "A falha deveria ser detectada.");

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        ItemAcervo preservado = acervo.buscarPorId(id)
            .orElseThrow(() -> new AssertionError(
                "O material deveria continuar cadastrado."
            ));

        verificar(preservado.isAtivo(),
            "O material deveria continuar ativo.");

        verificar(preservado.isDisponivel(),
            "A disponibilidade original deveria ser preservada.");

        verificar("Livro para Inativar".equals(preservado.getTitulo()),
            "O título deveria permanecer original.");

        verificarRegistroBanco(banco, id);

        System.out.println("OK: material permaneceu ativo.");
        System.out.println("OK: disponibilidade preservada.");
        System.out.println("OK: registro preservado no banco.");
        System.out.println("OK: rollback encerrou a transação.");
    }

    private static void verificarRegistroBanco(
            ConexaoBanco banco,
            int id
    ) throws Exception {

        String sql =
            "SELECT ativo, disponivel FROM material WHERE id = " + id;

        try (Statement st = banco.getConexaoJdbc().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            verificar(rs.next(), "Registro deveria existir.");

            verificar(rs.getInt("ativo") == 1,
                "Campo ativo deveria permanecer 1.");

            verificar(rs.getInt("disponivel") == 1,
                "Campo disponivel deveria permanecer 1.");
        }
    }

    private static void criarFalha(ConexaoBanco banco)
            throws Exception {

        String sql =
            "CREATE TRIGGER falha_inativacao_material "
            + "BEFORE UPDATE ON material "
            + "BEGIN "
            + "SELECT RAISE(ABORT, 'Falha simulada na inativacao'); "
            + "END;";

        try (Statement st = banco.getConexaoJdbc().createStatement()) {
            st.execute(sql);
        }
    }

    private static void removerFalha(ConexaoBanco banco)
            throws Exception {

        try (Statement st = banco.getConexaoJdbc().createStatement()) {
            st.execute(
                "DROP TRIGGER IF EXISTS falha_inativacao_material"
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
