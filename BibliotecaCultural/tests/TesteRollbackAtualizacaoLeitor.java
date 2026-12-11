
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

public class TesteRollbackAtualizacaoLeitor {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-rollback-atualizacao-leitor-",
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

                testarRollback(banco, leitores, transacao);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ROLLBACK DA ATUALIZACAO DO LEITOR PASSARAM!"
        );
    }

    private static void testarRollback(
            ConexaoBanco banco,
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) throws Exception {

        Leitor original = leitores.cadastrar(
            "Leitor Original",
            "original@theoria.com"
        );

        int leitorId = original.getId();

        try (Statement comando =
                banco.getConexaoJdbc().createStatement()) {

            comando.execute(
                "CREATE TRIGGER falhar_atualizacao_leitor "
                + "BEFORE UPDATE OF email ON leitor "
                + "BEGIN "
                + "SELECT RAISE(ABORT, 'Falha simulada na atualizacao'); "
                + "END"
            );
        }

        original.setNome("Nome Alterado");
        original.setEmail("alterado@theoria.com");

        boolean falhaDetectada = false;

        try {
            leitores.atualizar(original);

        } catch (RepositorioException esperado) {
            falhaDetectada = true;
        }

        verificar(
            falhaDetectada,
            "A falha simulada deveria impedir a atualizacao."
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
            "Leitor Original".equals(persistido.getNome()),
            "O nome original deveria ser preservado."
        );

        verificar(
            "original@theoria.com".equals(persistido.getEmail()),
            "O e-mail original deveria ser preservado."
        );

        verificar(
            persistido.isAtivo(),
            "O leitor deveria continuar ativo."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "O registro original deveria permanecer no banco."
        );

        System.out.println(
            "OK: falha de persistencia detectada."
        );

        System.out.println(
            "OK: nome original preservado."
        );

        System.out.println(
            "OK: e-mail original preservado."
        );

        System.out.println(
            "OK: leitor permaneceu ativo."
        );

        System.out.println(
            "OK: transacao encerrada apos o rollback."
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
