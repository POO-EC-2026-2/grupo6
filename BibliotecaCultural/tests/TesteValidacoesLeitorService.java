

package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.Leitor;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteValidacoesLeitorService {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-validacoes-leitor-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                LeitorRepositoryORMLite repositorio =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                GerenciadorTransacao transacao =
                    banco.getGerenciadorTransacao();

                LeitorService service = new LeitorService(
                    repositorio,
                    transacao
                );

                testarCadastroInvalido(service, transacao);
                testarPesquisaEmailInvalida(service, transacao);
                testarIdsInvalidos(service, transacao);
                testarAtualizacaoNula(service, transacao);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DE LEITOR PASSARAM!"
        );
    }

    private static void testarCadastroInvalido(
            LeitorService service,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> service.cadastrar(null, "teste@email.com"),
            "Nome nulo deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> service.cadastrar("", "teste@email.com"),
            "Nome vazio deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> service.cadastrar("   ", "teste@email.com"),
            "Nome com espaços deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> service.cadastrar("Leitor", null),
            "E-mail nulo deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> service.cadastrar("Leitor", ""),
            "E-mail vazio deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> service.cadastrar("Leitor", "email-invalido"),
            "E-mail inválido deveria ser rejeitado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Cadastros inválidos não deveriam iniciar transações."
        );

        verificar(
            service.listarTodos().isEmpty(),
            "Cadastros inválidos não deveriam inserir leitores."
        );

        System.out.println(
            "OK: dados inválidos rejeitados no cadastro."
        );
    }

    private static void testarPesquisaEmailInvalida(
            LeitorService service,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> service.buscarPorEmail(null),
            "Busca com e-mail nulo deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> service.buscarPorEmail(""),
            "Busca com e-mail vazio deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> service.buscarPorEmail("email-invalido"),
            "Busca com e-mail inválido deveria ser rejeitada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Pesquisas inválidas não deveriam iniciar transações."
        );

        System.out.println(
            "OK: e-mails inválidos rejeitados na pesquisa."
        );
    }

    private static void testarIdsInvalidos(
            LeitorService service,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> service.buscarPorId(0),
            "ID zero deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> service.buscarPorId(-1),
            "ID negativo deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> service.inativar(0),
            "Inativação com ID zero deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> service.inativar(-1),
            "Inativação com ID negativo deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> service.atualizar(
                new Leitor(
                    0,
                    "Leitor",
                    "leitorzero@email.com",
                    true
                )
            ),
            "Atualização com ID zero deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> service.atualizar(
                new Leitor(
                    -1,
                    "Leitor",
                    "leitornegativo@email.com",
                    true
                )
            ),
            "Atualização com ID negativo deveria ser rejeitada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "IDs inválidos não deveriam iniciar transações."
        );

        System.out.println(
            "OK: IDs inválidos rejeitados nas consultas, "
            + "inativações e atualizações."
        );
    }

    private static void testarAtualizacaoNula(
            LeitorService service,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> service.atualizar(null),
            "Atualização com leitor nulo deveria ser rejeitada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Atualização inválida não deveria iniciar transação."
        );

        System.out.println(
            "OK: atualização de leitor nulo rejeitada."
        );
    }

    private static void esperarIllegalArgument(
            Acao acao,
            String mensagem
    ) {

        try {
            acao.executar();

            throw new AssertionError(mensagem);

        } catch (IllegalArgumentException esperado) {
            // Resultado esperado.
        }
    }

    private static void verificar(
            boolean condicao,
            String mensagem
    ) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private interface Acao {
        void executar();
    }
}

