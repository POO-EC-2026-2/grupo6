
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteAtualizacaoNaoReativaLeitorInativado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-leitor-inativo-",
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

                testarAtualizacao(
                    leitores,
                    transacao
                );
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ATUALIZACAO DO LEITOR INATIVO PASSARAM!"
        );
    }

    private static void testarAtualizacao(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor cadastrado = leitores.cadastrar(
            "Leitor Original",
            "original@theoria.com"
        );

        int leitorId = cadastrado.getId();

        verificar(
            leitores.inativar(leitorId),
            "O leitor deveria ser inativado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação de inativação deveria estar encerrada."
        );

        Leitor persistido = leitores.buscarPorId(leitorId)
            .orElseThrow(() ->
                new AssertionError("Leitor não encontrado.")
            );

        verificar(
            !persistido.isAtivo(),
            "O leitor deveria estar inativo antes da atualização."
        );

        Leitor dadosAtualizados = new Leitor(
            leitorId,
            "Leitor Atualizado",
            "atualizado@theoria.com",
            true
        );

        verificar(
            leitores.atualizar(dadosAtualizados),
            "A atualização dos dados deveria ser realizada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação de atualização deveria estar encerrada."
        );

        Leitor resultado = leitores.buscarPorId(leitorId)
            .orElseThrow(() ->
                new AssertionError(
                    "O leitor atualizado deveria continuar cadastrado."
                )
            );

        verificar(
            "Leitor Atualizado".equals(resultado.getNome()),
            "O novo nome deveria ser persistido."
        );

        verificar(
            "atualizado@theoria.com".equals(resultado.getEmail()),
            "O novo e-mail deveria ser persistido."
        );

        verificar(
            !resultado.isAtivo(),
            "A atualização não deveria reativar o leitor."
        );

        verificar(
            leitores.listarAtivos().isEmpty(),
            "O leitor inativo não deveria aparecer entre os ativos."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "O registro do leitor deveria continuar preservado."
        );

        System.out.println(
            "OK: dados cadastrais atualizados."
        );

        System.out.println(
            "OK: leitor permaneceu inativo."
        );

        System.out.println(
            "OK: leitor não apareceu na lista de ativos."
        );

        System.out.println(
            "OK: registro preservado no banco."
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
