
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import exception.RegraNegocioException;
import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteAtualizacaoBloqueiaEmailDeLeitorInativado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-email-inativo-",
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

                testarBloqueioEmailInativo(leitores, transacao);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE BLOQUEIO DE EMAIL INATIVO PASSARAM!"
        );
    }

    private static void testarBloqueioEmailInativo(
            LeitorService leitores,
            GerenciadorTransacao transacao
    ) {

        Leitor original = leitores.cadastrar(
            "Leitor Original",
            "original@theoria.com"
        );

        Leitor outro = leitores.cadastrar(
            "Outro Leitor",
            "outro@theoria.com"
        );

        verificar(
            leitores.inativar(original.getId()),
            "O leitor original deveria ser inativado."
        );

        outro.setNome("Outro Leitor Atualizado");
        outro.setEmail(" ORIGINAL@THEORIA.COM ");

        boolean bloqueado = false;

        try {
            leitores.atualizar(outro);

        } catch (RegraNegocioException esperado) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "A atualização não deveria reutilizar e-mail de leitor inativo."
        );

        Leitor originalPersistido = leitores.buscarPorId(
            original.getId()
        ).orElseThrow(() ->
            new AssertionError("Leitor original não encontrado.")
        );

        Leitor outroPersistido = leitores.buscarPorId(
            outro.getId()
        ).orElseThrow(() ->
            new AssertionError("Outro leitor não encontrado.")
        );

        verificar(
            !originalPersistido.isAtivo(),
            "O leitor original deveria continuar inativo."
        );

        verificar(
            "original@theoria.com".equals(
                originalPersistido.getEmail()
            ),
            "O e-mail do leitor inativo deveria ser preservado."
        );

        verificar(
            "Outro Leitor".equals(outroPersistido.getNome()),
            "O nome original do outro leitor deveria ser preservado."
        );

        verificar(
            "outro@theoria.com".equals(outroPersistido.getEmail()),
            "O e-mail original do outro leitor deveria ser preservado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada após a falha."
        );

        System.out.println(
            "OK: atualização com e-mail de leitor inativo bloqueada."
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
