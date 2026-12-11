
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteAtualizacaoLeitorInexistenteSemAlterarDados {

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

                testarAtualizacaoInexistente(leitores, transacao);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ATUALIZACAO INEXISTENTE PASSARAM!"
        );
    }

    private static void testarAtualizacaoInexistente(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor cadastrado = leitores.cadastrar(
            "Leitor Existente",
            "existente@theoria.com"
        );

        Leitor inexistente = new Leitor(
            999,
            "Leitor Falso",
            "falso@theoria.com",
            true
        );

        boolean atualizado = leitores.atualizar(inexistente);

        verificar(
            !atualizado,
            "A atualização de um leitor inexistente deveria retornar false."
        );

        Leitor original = leitores.buscarPorId(
            cadastrado.getId()
        ).orElseThrow(() ->
            new AssertionError("O leitor original deveria continuar cadastrado.")
        );

        verificar(
            "Leitor Existente".equals(original.getNome()),
            "O nome do leitor original não deveria ser alterado."
        );

        verificar(
            "existente@theoria.com".equals(original.getEmail()),
            "O e-mail do leitor original não deveria ser alterado."
        );

        verificar(
            leitores.buscarPorId(999).isEmpty(),
            "O leitor inexistente não deveria ser criado pela atualização."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada após a atualização."
        );

        System.out.println(
            "OK: atualização de ID inexistente retorna false."
        );

        System.out.println(
            "OK: dados do leitor existente permanecem preservados."
        );

        System.out.println(
            "OK: nenhum registro é criado pela atualização."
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
