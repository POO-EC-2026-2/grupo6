
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import exception.RegraNegocioException;
import model.Leitor;
import persistence.ConexaoBanco;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteCadastroEmailNormalizado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-cadastro-email-normalizado-",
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

                testarCadastroNormalizado(leitores);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE CADASTRO DE EMAIL NORMALIZADO PASSARAM!"
        );
    }

    private static void testarCadastroNormalizado(
            LeitorService leitores
    ) {

        Leitor cadastrado = leitores.cadastrar(
            "Leitor de Teste",
            "  NOVO@THEORIA.COM  "
        );

        verificar(
            "novo@theoria.com".equals(cadastrado.getEmail()),
            "O e-mail deveria ser salvo normalizado."
        );

        Leitor encontrado = leitores.buscarPorEmail(
            "  Novo@Theoria.com "
        ).orElseThrow(() ->
            new AssertionError(
                "O leitor deveria ser encontrado pelo e-mail normalizado."
            )
        );

        verificar(
            encontrado.getId() == cadastrado.getId(),
            "A pesquisa deveria retornar o leitor cadastrado."
        );

        boolean duplicidadeBloqueada = false;

        try {
            leitores.cadastrar(
                "Outro Leitor",
                "Novo@Theoria.com"
            );

        } catch (RegraNegocioException esperado) {
            duplicidadeBloqueada = true;
        }

        verificar(
            duplicidadeBloqueada,
            "O cadastro deveria bloquear e-mails duplicados."
        );

        verificar(
            leitores.buscarPorEmail("novo@theoria.com")
                .orElseThrow()
                .getId() == cadastrado.getId(),
            "O cadastro duplicado não deveria substituir o leitor original."
        );

        System.out.println(
            "OK: e-mail salvo em formato normalizado."
        );

        System.out.println(
            "OK: pesquisa com espaços e letras maiúsculas."
        );

        System.out.println(
            "OK: duplicidade bloqueada após normalização."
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
