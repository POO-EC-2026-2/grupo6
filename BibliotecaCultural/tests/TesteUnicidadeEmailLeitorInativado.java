
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import exception.RegraNegocioException;
import model.Leitor;
import persistence.ConexaoBanco;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteUnicidadeEmailLeitorInativado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-email-leitor-inativo-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                LeitorRepositoryORMLite repositorio =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                LeitorService leitores = new LeitorService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarUnicidade(leitores);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE UNICIDADE DE EMAIL DO LEITOR INATIVO PASSARAM!"
        );
    }

    private static void testarUnicidade(
            LeitorService leitores
    ) {

        Leitor original = leitores.cadastrar(
            "Leitor Original",
            "unico@theoria.com"
        );

        verificar(
            leitores.inativar(original.getId()),
            "O leitor original deveria ser inativado."
        );

        boolean bloqueado = false;

        try {
            leitores.cadastrar(
                "Novo Leitor",
                "unico@theoria.com"
            );

        } catch (RegraNegocioException esperado) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "O e-mail de um leitor inativo não deveria ser reutilizado."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "O cadastro duplicado não deveria criar outro registro."
        );

        verificar(
            leitores.listarAtivos().isEmpty(),
            "O leitor original deveria continuar inativo."
        );

        Leitor persistido = leitores.buscarPorId(original.getId())
            .orElseThrow(() ->
                new AssertionError("O leitor original deveria existir.")
            );

        verificar(
            !persistido.isAtivo(),
            "O leitor original deveria permanecer inativo."
        );

        verificar(
            "unico@theoria.com".equals(persistido.getEmail()),
            "O e-mail original deveria permanecer preservado."
        );

        System.out.println(
            "OK: e-mail de leitor inativo não foi reutilizado."
        );

        System.out.println(
            "OK: cadastro duplicado foi bloqueado."
        );

        System.out.println(
            "OK: registro original permaneceu preservado."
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
