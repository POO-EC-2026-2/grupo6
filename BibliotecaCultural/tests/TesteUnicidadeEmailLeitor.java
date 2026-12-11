
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import exception.RegraNegocioException;

import model.Leitor;

import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;

import repository.LeitorRepositoryORMLite;

import service.leitor.LeitorService;

public class TesteUnicidadeEmailLeitor {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-unicidade-email-",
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

                testarCadastroComEmailDuplicado(
                    leitores,
                    transacao
                );

                testarAtualizacaoComEmailDeOutroLeitor(
                    leitores,
                    transacao
                );

                testarAtualizacaoComMesmoEmail(
                    leitores,
                    transacao
                );
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE UNICIDADE DE EMAIL PASSARAM!"
        );
    }

    private static void testarCadastroComEmailDuplicado(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor original = leitores.cadastrar(
            "Leitor Original",
            "original@theoria.com"
        );

        boolean bloqueado = false;

        try {
            leitores.cadastrar(
                "Leitor Duplicado",
                "original@theoria.com"
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "O cadastro com e-mail já utilizado deveria ser bloqueado."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "O cadastro duplicado não deveria inserir outro leitor."
        );

        verificar(
            leitores.buscarPorId(original.getId()).isPresent(),
            "O leitor original deveria continuar cadastrado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação do cadastro duplicado deveria ser encerrada."
        );

        System.out.println(
            "OK: cadastro com e-mail duplicado bloqueado."
        );
    }

    private static void testarAtualizacaoComEmailDeOutroLeitor(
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

        segundo.setEmail(primeiro.getEmail());

        boolean bloqueado = false;

        try {
            leitores.atualizar(segundo);

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "A atualização com e-mail de outro leitor deveria ser bloqueada."
        );

        Leitor persistido = leitores.buscarPorId(
            segundo.getId()
        ).orElseThrow(() ->
            new AssertionError("Segundo leitor não encontrado.")
        );

        verificar(
            "segundo@theoria.com".equals(persistido.getEmail()),
            "O e-mail original do segundo leitor deveria ser preservado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação da atualização inválida deveria ser encerrada."
        );

        System.out.println(
            "OK: atualização com e-mail de outro leitor bloqueada."
        );
    }

    private static void testarAtualizacaoComMesmoEmail(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor leitor = leitores.cadastrar(
            "Leitor Atualizavel",
            "atualizavel@theoria.com"
        );

        leitor.setNome("Leitor Atualizado");

        boolean atualizado = leitores.atualizar(leitor);

        verificar(
            atualizado,
            "O leitor deveria poder manter seu próprio e-mail."
        );

        Leitor persistido = leitores.buscarPorId(
            leitor.getId()
        ).orElseThrow(() ->
            new AssertionError("Leitor atualizado não encontrado.")
        );

        verificar(
            "Leitor Atualizado".equals(persistido.getNome()),
            "O novo nome deveria ser persistido."
        );

        verificar(
            "atualizavel@theoria.com".equals(persistido.getEmail()),
            "O e-mail original deveria permanecer associado ao leitor."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação da atualização deveria ser encerrada."
        );

        System.out.println(
            "OK: atualização mantendo o próprio e-mail."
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
