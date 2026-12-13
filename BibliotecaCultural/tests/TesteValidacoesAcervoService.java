
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.Livro;
import model.MangaHQs;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

public class TesteValidacoesAcervoService {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-validacoes-acervo-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                GerenciadorTransacao transacao =
                    banco.getGerenciadorTransacao();

                AcervoService acervo = new AcervoService(
                    repositorio,
                    transacao
                );

                testarIdsInvalidos(acervo, transacao);
                testarPesquisaInvalida(acervo, transacao);
                testarCadastroNulo(acervo, transacao);
                testarAtualizacaoInvalida(acervo, transacao);
                testarMaterialInexistente(acervo);
                testarValidacoesLivro(transacao);
                testarValidacoesMangaHQ(transacao);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DO ACERVO PASSARAM!"
        );
    }

    private static void testarIdsInvalidos(
            AcervoService acervo,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> acervo.buscarPorId(0),
            "ID zero deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> acervo.buscarPorId(-1),
            "ID negativo deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> acervo.inativar(0),
            "Inativação com ID zero deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> acervo.remover(-5),
            "Remoção com ID negativo deveria ser rejeitada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Validações de ID não deveriam iniciar transações."
        );

        System.out.println("OK: IDs inválidos rejeitados.");
    }

    private static void testarPesquisaInvalida(
            AcervoService acervo,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> acervo.buscarPorTitulo(null),
            "Pesquisa com termo nulo deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> acervo.buscarPorTitulo(""),
            "Pesquisa com termo vazio deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> acervo.buscarPorTitulo("   "),
            "Pesquisa com espaços deveria ser rejeitada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Pesquisas inválidas não deveriam iniciar transações."
        );

        System.out.println("OK: termos de pesquisa inválidos rejeitados.");
    }

    private static void testarCadastroNulo(
            AcervoService acervo,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> acervo.cadastrar(null),
            "Cadastro de material nulo deveria ser rejeitado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Cadastro nulo não deveria iniciar uma transação."
        );

        verificar(
            acervo.listarTodos().isEmpty(),
            "Cadastro nulo não deveria inserir materiais."
        );

        System.out.println(
            "OK: cadastro de material nulo rejeitado."
        );
    }

    private static void testarAtualizacaoInvalida(
            AcervoService acervo,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> acervo.atualizar(null),
            "Atualização de material nulo deveria ser rejeitada."
        );

        Livro semId = novoLivro();

        esperarIllegalArgument(
            () -> acervo.atualizar(semId),
            "Atualização de material sem ID deveria ser rejeitada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Atualizações inválidas não deveriam iniciar transações."
        );

        System.out.println(
            "OK: materiais inválidos rejeitados na atualização."
        );
    }

    private static void testarMaterialInexistente(
            AcervoService acervo
    ) {

        verificar(
            !acervo.buscarPorId(99999).isPresent(),
            "ID válido inexistente deveria retornar Optional vazio."
        );

        verificar(
            !acervo.inativar(99999),
            "Inativação de material inexistente deveria retornar false."
        );

        System.out.println(
            "OK: material inexistente tratado corretamente."
        );
    }

    private static void testarValidacoesLivro(
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> new Livro(
                null, "Autor", 2024, "ISBN-TESTE", 100
            ),
            "Livro com título nulo deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> new Livro(
                "Título", "   ", 2024, "ISBN-TESTE", 100
            ),
            "Livro com autor vazio deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> new Livro(
                "Título", "Autor", 0, "ISBN-TESTE", 100
            ),
            "Livro com ano inválido deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> new Livro(
                "Título", "Autor", 2024, "", 100
            ),
            "Livro sem ISBN deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> new Livro(
                "Título", "Autor", 2024, "ISBN-TESTE", 0
            ),
            "Livro com páginas inválidas deveria ser rejeitado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Validações de livro não deveriam iniciar transações."
        );

        System.out.println(
            "OK: validações de título, autor, ano, ISBN e páginas."
        );
    }

    private static void testarValidacoesMangaHQ(
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> new MangaHQs(
                "Título", "Autor", 2024, 0, "Editora", "Mangá"
            ),
            "Volume zero deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> new MangaHQs(
                "Título", "Autor", 2024, 1, "   ", "Mangá"
            ),
            "Editora vazia deveria ser rejeitada."
        );

        esperarIllegalArgument(
            () -> new MangaHQs(
                "Título", "Autor", 2024, 1, "Editora", "Livro"
            ),
            "Tipo inválido deveria ser rejeitado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Validações de mangá/HQ não deveriam iniciar transações."
        );

        System.out.println(
            "OK: validações de volume, editora e tipo."
        );
    }

    private static Livro novoLivro() {
        return new Livro(
            "Livro sem ID",
            "Autor",
            2024,
            "ISBN-TESTE",
            100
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

