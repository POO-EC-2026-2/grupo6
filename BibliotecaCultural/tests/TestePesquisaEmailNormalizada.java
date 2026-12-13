
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TestePesquisaEmailNormalizada {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-pesquisa-email-",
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

                testarPesquisaNormalizada(leitores, transacao);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE PESQUISA NORMALIZADA PASSARAM!"
        );
    }

    private static void testarPesquisaNormalizada(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor cadastrado = leitores.cadastrar(
            "Leitor de Teste",
            "leitor@theoria.com"
        );

        Optional<Leitor> resultado = leitores.buscarPorEmail(
            "  LEITOR@THEORIA.COM  "
        );

        verificar(
            resultado.isPresent(),
            "A pesquisa deveria encontrar o e-mail normalizado."
        );

        verificar(
            resultado.get().getId() == cadastrado.getId(),
            "A pesquisa deveria retornar o leitor correto."
        );

        verificar(
            resultado.get().getEmail().equals(
                "leitor@theoria.com"
            ),
            "O e-mail retornado deveria estar em letras minúsculas."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A pesquisa deveria deixar a transação encerrada."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "A pesquisa não deveria criar leitores adicionais."
        );

        System.out.println(
            "OK: pesquisa aceita letras maiúsculas e espaços."
        );

        System.out.println(
            "OK: leitor correto retornado."
        );

        System.out.println(
            "OK: e-mail armazenado normalizado."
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
