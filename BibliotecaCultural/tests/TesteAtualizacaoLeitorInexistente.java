
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteAtualizacaoLeitorInexistente {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-leitor-inexistente-",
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

                testarAtualizacaoInexistente(
                    leitores,
                    transacao
                );
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ATUALIZACAO DE LEITOR INEXISTENTE PASSARAM!"
        );
    }

    private static void testarAtualizacaoInexistente(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor inexistente = new Leitor(
            999,
            "Leitor Inexistente",
            "inexistente@theoria.com",
            true
        );

        verificar(
            !leitores.atualizar(inexistente),
            "A atualização de um leitor inexistente deveria retornar false."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        verificar(
            leitores.listarTodos().isEmpty(),
            "A atualização não deveria cadastrar um novo leitor."
        );

        verificar(
            !leitores.buscarPorId(999).isPresent(),
            "O ID inexistente não deveria passar a existir."
        );

        System.out.println(
            "OK: atualização de ID inexistente retornou false."
        );

        System.out.println(
            "OK: nenhum registro foi criado."
        );

        System.out.println(
            "OK: transação encerrada corretamente."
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
