
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import exception.RegraNegocioException;
import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteFalhaAtualizacaoPreservaDadosLeitor {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-falha-atualizacao-leitor-",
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

                testarPreservacaoDosDados(
                    leitores,
                    transacao
                );
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE PRESERVACAO DOS DADOS DO LEITOR PASSARAM!"
        );
    }

    private static void testarPreservacaoDosDados(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor primeiro = leitores.cadastrar(
            "Primeiro Leitor",
            "primeiro@theoria.com"
        );

        Leitor segundo = leitores.cadastrar(
            "Segundo Leitor",
            "segundo@theoria.com"
        );

        segundo.setNome("Nome Alterado");
        segundo.setEmail(primeiro.getEmail());

        boolean bloqueado = false;

        try {
            leitores.atualizar(segundo);

        } catch (RegraNegocioException esperado) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "A atualização com e-mail duplicado deveria ser bloqueada."
        );

        Leitor segundoPersistido = leitores.buscarPorId(
            segundo.getId()
        ).orElseThrow(() ->
            new AssertionError("Segundo leitor não encontrado.")
        );

        verificar(
            "Segundo Leitor".equals(segundoPersistido.getNome()),
            "O nome original do segundo leitor deveria ser preservado."
        );

        verificar(
            "segundo@theoria.com".equals(
                segundoPersistido.getEmail()
            ),
            "O e-mail original do segundo leitor deveria ser preservado."
        );

        Leitor primeiroPersistido = leitores.buscarPorId(
            primeiro.getId()
        ).orElseThrow(() ->
            new AssertionError("Primeiro leitor não encontrado.")
        );

        verificar(
            "Primeiro Leitor".equals(primeiroPersistido.getNome()),
            "O nome do primeiro leitor não deveria ser alterado."
        );

        verificar(
            "primeiro@theoria.com".equals(
                primeiroPersistido.getEmail()
            ),
            "O e-mail do primeiro leitor não deveria ser alterado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada após a falha."
        );

        System.out.println(
            "OK: atualização inválida bloqueada."
        );

        System.out.println(
            "OK: dados originais dos dois leitores preservados."
        );

        System.out.println(
            "OK: transação encerrada após a falha."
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
