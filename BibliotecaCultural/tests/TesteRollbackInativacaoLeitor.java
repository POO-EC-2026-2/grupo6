
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;

import exception.RepositorioException;
import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteRollbackInativacaoLeitor {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-rollback-inativacao-leitor-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                GerenciadorTransacao transacao =
                    banco.getGerenciadorTransacao();

                LeitorRepositoryORMLite repositorio =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                LeitorService leitores = new LeitorService(
                    repositorio,
                    transacao
                );

                testarRollback(
                    banco,
                    leitores,
                    transacao
                );
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ROLLBACK DA INATIVACAO DO LEITOR PASSARAM!"
        );
    }

    private static void testarRollback(
            ConexaoBanco banco,
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) throws Exception {

        Leitor leitor = leitores.cadastrar(
            "Leitor Teste",
            "rollback@theoria.com"
        );

        int leitorId = leitor.getId();

        try (Statement comando =
                banco.getConexaoJdbc().createStatement()) {

            comando.execute(
                "CREATE TRIGGER falhar_inativacao_leitor "
                + "BEFORE UPDATE OF ativo ON leitor "
                + "BEGIN "
                + "SELECT RAISE(ABORT, 'Falha simulada na inativacao'); "
                + "END"
            );
        }

        boolean falhaDetectada = false;

        try {
            leitores.inativar(leitorId);

        } catch (RepositorioException esperado) {
            falhaDetectada = true;
        }

        verificar(
            falhaDetectada,
            "A falha simulada deveria impedir a inativacao."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transacao deveria estar encerrada apos o rollback."
        );

        Leitor persistido = leitores.buscarPorId(leitorId)
            .orElseThrow(() ->
                new AssertionError("Leitor nao encontrado apos a falha.")
            );

        verificar(
            persistido.isAtivo(),
            "O leitor deveria continuar ativo apos o rollback."
        );

        verificar(
            leitores.listarAtivos().size() == 1,
            "O leitor deveria continuar na lista de leitores ativos."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "O registro do leitor deveria permanecer no banco."
        );

        System.out.println(
            "OK: falha de persistencia detectada."
        );

        System.out.println(
            "OK: rollback preservou o leitor ativo."
        );

        System.out.println(
            "OK: leitor permaneceu na lista de ativos."
        );

        System.out.println(
            "OK: registro preservado no banco."
        );

        System.out.println(
            "OK: transacao encerrada apos a falha."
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
