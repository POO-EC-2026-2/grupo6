
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteAtualizacaoEmailNormalizado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-email-",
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

                testarAtualizacaoNormalizada(leitores, transacao);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ATUALIZACAO DE EMAIL PASSARAM!"
        );
    }

    private static void testarAtualizacaoNormalizada(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor cadastrado = leitores.cadastrar(
            "Leitor Original",
            "leitor@theoria.com"
        );

        Leitor atualizado = new Leitor(
            cadastrado.getId(),
            "Leitor Atualizado",
            "  LEITOR@THEORIA.COM  ",
            true
        );

        boolean resultado = leitores.atualizar(atualizado);

        verificar(
            resultado,
            "A atualização deveria aceitar o próprio e-mail normalizado."
        );

        Optional<Leitor> consulta = leitores.buscarPorId(
            cadastrado.getId()
        );

        verificar(
            consulta.isPresent(),
            "O leitor atualizado deveria continuar cadastrado."
        );

        verificar(
            consulta.get().getNome().equals("Leitor Atualizado"),
            "O nome deveria ter sido atualizado."
        );

        verificar(
            consulta.get().getEmail().equals("leitor@theoria.com"),
            "O e-mail deveria permanecer normalizado."
        );

        verificar(
            consulta.get().isAtivo(),
            "O leitor deveria continuar ativo."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada após a atualização."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "A atualização não deveria criar outro leitor."
        );

        System.out.println(
            "OK: atualização aceita o próprio e-mail normalizado."
        );

        System.out.println(
            "OK: nome e e-mail atualizados corretamente."
        );

        System.out.println(
            "OK: leitor permanece ativo e sem duplicação."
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
