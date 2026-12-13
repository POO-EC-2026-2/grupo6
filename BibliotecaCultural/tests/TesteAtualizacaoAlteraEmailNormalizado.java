
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteAtualizacaoAlteraEmailNormalizado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-altera-email-",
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

                testarAlteracaoEmail(leitores, transacao);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ALTERACAO DE EMAIL PASSARAM!"
        );
    }

    private static void testarAlteracaoEmail(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor cadastrado = leitores.cadastrar(
            "Leitor de Teste",
            "antigo@theoria.com"
        );

        Leitor atualizado = new Leitor(
            cadastrado.getId(),
            "Leitor de Teste",
            "  NOVO@THEORIA.COM  ",
            true
        );

        verificar(
            leitores.atualizar(atualizado),
            "A alteração do e-mail deveria ser concluída."
        );

        Optional<Leitor> pesquisaAntiga =
            leitores.buscarPorEmail("antigo@theoria.com");

        Optional<Leitor> pesquisaNova =
            leitores.buscarPorEmail("  NOVO@THEORIA.COM  ");

        verificar(
            !pesquisaAntiga.isPresent(),
            "O e-mail antigo não deveria mais localizar o leitor."
        );

        verificar(
            pesquisaNova.isPresent(),
            "O novo e-mail deveria localizar o leitor."
        );

        verificar(
            pesquisaNova.get().getId() == cadastrado.getId(),
            "A pesquisa deveria retornar o mesmo leitor."
        );

        verificar(
            "novo@theoria.com".equals(
                pesquisaNova.get().getEmail()
            ),
            "O novo e-mail deveria estar normalizado."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "A alteração não deveria criar outro leitor."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria permanecer encerrada."
        );

        System.out.println(
            "OK: e-mail antigo deixou de localizar o leitor."
        );

        System.out.println(
            "OK: novo e-mail normalizado localiza o leitor."
        );

        System.out.println(
            "OK: identificador e quantidade de leitores preservados."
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
