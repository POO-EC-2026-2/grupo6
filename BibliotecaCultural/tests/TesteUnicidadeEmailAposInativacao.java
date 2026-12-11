
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import exception.RegraNegocioException;
import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteUnicidadeEmailAposInativacao {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-email-inativado-",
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

                testarUnicidadeAposInativacao(
                    leitores,
                    transacao
                );
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE UNICIDADE APOS INATIVACAO PASSARAM!"
        );
    }

    private static void testarUnicidadeAposInativacao(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor original = leitores.cadastrar(
            "Leitor Original",
            "original@theoria.com"
        );

        verificar(
            leitores.inativar(original.getId()),
            "O leitor original deveria ser inativado."
        );

        verificar(
            !leitores.buscarPorId(original.getId())
                .orElseThrow(() -> new AssertionError(
                    "O registro do leitor deveria ser preservado."
                ))
                .isAtivo(),
            "O leitor deveria permanecer inativo."
        );

        boolean cadastroBloqueado = false;

        try {
            leitores.cadastrar(
                "Novo Leitor",
                " ORIGINAL@THEORIA.COM "
            );

        } catch (RegraNegocioException esperado) {
            cadastroBloqueado = true;
        }

        verificar(
            cadastroBloqueado,
            "O e-mail de leitor inativo não deveria ser reutilizado."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "O cadastro duplicado não deveria criar outro leitor."
        );

        verificar(
            leitores.listarAtivos().isEmpty(),
            "Não deveria existir leitor ativo após a tentativa."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        System.out.println(
            "OK: leitor inativado preservado."
        );

        System.out.println(
            "OK: reutilização do e-mail bloqueada."
        );

        System.out.println(
            "OK: nenhum leitor duplicado foi cadastrado."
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
