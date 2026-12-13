
package tests;

import exception.RepositorioException;
import model.Leitor;
import persistence.ConexaoBanco;
import repository.LeitorRepositoryORMLite;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Testa o tratamento de falhas de persistencia.
 */
public class TesteRepositorioException {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-repositorio-exception-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                LeitorRepositoryORMLite repositorio =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                testarFalhaPorEmailDuplicado(repositorio);
                testarValidacaoDeEntrada(repositorio);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE EXCECOES DO REPOSITORIO PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarFalhaPorEmailDuplicado(
            LeitorRepositoryORMLite repositorio
    ) {

        String email = "duplicado@theoria.com";

        repositorio.salvar(
            new Leitor("Primeiro Leitor", email)
        );

        boolean excecaoLancada = false;

        try {
            repositorio.salvar(
                new Leitor("Segundo Leitor", email)
            );

        } catch (RepositorioException erro) {

            excecaoLancada = true;

            verificar(
                erro.getMessage() != null
                    && erro.getMessage().contains(
                        "Não foi possível cadastrar o leitor."
                    ),
                "A mensagem da excecao deveria identificar a operacao."
            );

            verificar(
                erro.getCause() != null,
                "A excecao deveria preservar a causa SQL original."
            );
        }

        verificar(
            excecaoLancada,
            "O cadastro duplicado deveria lancar RepositorioException."
        );

        verificar(
            repositorio.listarTodos().size() == 1,
            "O cadastro duplicado nao deveria criar outro leitor."
        );

        System.out.println(
            "OK: falha SQL convertida em RepositorioException."
        );

        System.out.println(
            "OK: causa original preservada."
        );
    }

    private static void testarValidacaoDeEntrada(
            LeitorRepositoryORMLite repositorio
    ) {

        boolean excecaoLancada = false;

        try {
            repositorio.salvar(null);

        } catch (IllegalArgumentException erro) {
            excecaoLancada = true;
        }

        verificar(
            excecaoLancada,
            "O repositorio deveria rejeitar leitor nulo."
        );

        System.out.println(
            "OK: validacao de entrada mantida."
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
