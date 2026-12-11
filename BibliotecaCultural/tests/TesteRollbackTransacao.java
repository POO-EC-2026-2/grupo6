
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;

/**
 * Testa rollback e commit de transacoes com SQLite e ORMLite.
 */
public class TesteRollbackTransacao {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-rollback-teste-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                GerenciadorTransacao transacao =
                    banco.getGerenciadorTransacao();

                LeitorRepositoryORMLite repositorio =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                testarRollback(transacao, repositorio);
                testarCommit(transacao, repositorio);
                testarEstadoFinal(transacao);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE TRANSACAO FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollback(
            GerenciadorTransacao transacao,
            LeitorRepositoryORMLite repositorio
    ) throws Exception {

        String email = "rollback@theoria.com";
        boolean falhaSimulada = false;

        try {
            transacao.iniciar();

            repositorio.salvar(
                new Leitor(
                    "Leitor Rollback",
                    email
                )
            );

            throw new RuntimeException(
                "Falha simulada para testar rollback."
            );

        } catch (RuntimeException erro) {

            falhaSimulada = true;

            if (transacao.isTransacaoAtiva()) {
                transacao.rollback();
            }
        }

        verificar(
            falhaSimulada,
            "A falha simulada deveria ter ocorrido."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transacao deveria estar encerrada apos rollback."
        );

        Optional<Leitor> leitor =
            repositorio.buscarPorEmail(email);

        verificar(
            !leitor.isPresent(),
            "O leitor deveria ter sido removido pelo rollback."
        );

        System.out.println(
            "OK: rollback desfez a insercao."
        );
    }

    private static void testarCommit(
            GerenciadorTransacao transacao,
            LeitorRepositoryORMLite repositorio
    ) throws Exception {

        String email = "commit@theoria.com";

        transacao.iniciar();

        repositorio.salvar(
            new Leitor(
                "Leitor Commit",
                email
            )
        );

        transacao.confirmar();

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transacao deveria estar encerrada apos commit."
        );

        Optional<Leitor> leitor =
            repositorio.buscarPorEmail(email);

        verificar(
            leitor.isPresent(),
            "O leitor deveria permanecer salvo apos commit."
        );

        System.out.println(
            "OK: commit confirmou a insercao."
        );
    }

    private static void testarEstadoFinal(
            GerenciadorTransacao transacao
    ) {

        verificar(
            !transacao.isTransacaoAtiva(),
            "Nao deveria existir transacao ativa ao finalizar."
        );

        System.out.println(
            "OK: estado final da transacao."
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
