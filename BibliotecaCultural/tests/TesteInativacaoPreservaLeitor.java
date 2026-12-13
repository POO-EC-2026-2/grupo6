
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteInativacaoPreservaLeitor {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-inativacao-leitor-",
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

                testarInativacao(
                    leitores,
                    transacao
                );
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE INATIVACAO DO LEITOR PASSARAM!"
        );
    }

    private static void testarInativacao(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor cadastrado = leitores.cadastrar(
            "Leitor para Inativacao",
            "inativacao@theoria.com"
        );

        int leitorId = cadastrado.getId();

        verificar(
            cadastrado.isAtivo(),
            "O leitor deveria começar ativo."
        );

        verificar(
            leitores.listarAtivos().size() == 1,
            "O leitor deveria aparecer na lista de ativos."
        );

        boolean inativado = leitores.inativar(leitorId);

        verificar(
            inativado,
            "A primeira inativação deveria retornar true."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada após a inativação."
        );

        Leitor persistido = leitores.buscarPorId(leitorId)
            .orElseThrow(() ->
                new AssertionError(
                    "O leitor inativado deveria continuar cadastrado."
                )
            );

        verificar(
            !persistido.isAtivo(),
            "O leitor deveria estar marcado como inativo."
        );

        verificar(
            leitores.listarAtivos().isEmpty(),
            "O leitor inativado não deveria aparecer entre os ativos."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "O registro do leitor deveria permanecer no banco."
        );

        verificar(
            "Leitor para Inativacao".equals(persistido.getNome()),
            "O nome do leitor deveria ser preservado."
        );

        verificar(
            "inativacao@theoria.com".equals(persistido.getEmail()),
            "O e-mail do leitor deveria ser preservado."
        );

        System.out.println(
            "OK: leitor inativado e removido da lista de ativos."
        );

        System.out.println(
            "OK: registro e dados do leitor preservados."
        );

        boolean segundaInativacao = leitores.inativar(leitorId);

        verificar(
            !segundaInativacao,
            "A segunda inativação deveria retornar false."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada após a segunda tentativa."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "A segunda tentativa não deveria remover o registro."
        );

        verificar(
            !leitores.buscarPorId(leitorId)
                .orElseThrow(() ->
                    new AssertionError("Leitor não encontrado.")
                )
                .isAtivo(),
            "A segunda tentativa não deveria reativar o leitor."
        );

        System.out.println(
            "OK: inativação repetida não altera o registro."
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
