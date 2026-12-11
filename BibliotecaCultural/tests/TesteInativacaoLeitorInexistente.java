
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteInativacaoLeitorInexistente {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-inativacao-inexistente-",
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

                testarInativacaoInexistente(leitores, transacao);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE INATIVACAO INEXISTENTE PASSARAM!"
        );
    }

    private static void testarInativacaoInexistente(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor cadastrado = leitores.cadastrar(
            "Leitor Preservado",
            "preservado@theoria.com"
        );

        boolean inativado = leitores.inativar(999);

        verificar(
            !inativado,
            "A inativação de leitor inexistente deveria retornar false."
        );

        Leitor original = leitores.buscarPorId(
            cadastrado.getId()
        ).orElseThrow(() ->
            new AssertionError("O leitor cadastrado deveria continuar existindo.")
        );

        verificar(
            original.isAtivo(),
            "O leitor existente deveria continuar ativo."
        );

        verificar(
            "Leitor Preservado".equals(original.getNome()),
            "O nome do leitor existente deveria permanecer igual."
        );

        verificar(
            "preservado@theoria.com".equals(original.getEmail()),
            "O e-mail do leitor existente deveria permanecer igual."
        );

        verificar(
            leitores.buscarPorId(999).isEmpty(),
            "O leitor inexistente não deveria ser criado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        System.out.println(
            "OK: inativação de ID inexistente retorna false."
        );

        System.out.println(
            "OK: leitor existente permanece ativo e inalterado."
        );

        System.out.println(
            "OK: nenhum registro é criado."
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
