
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import model.ItemAcervo;
import model.Livro;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;

import service.acervo.AcervoService;

public class TesteInativacaoPreservaDadosLivro {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-inativacao-livro-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService acervo = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarPreservacao(acervo, banco);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE INATIVACAO DE LIVROS PASSARAM!"
        );
    }

    private static void testarPreservacao(
            AcervoService acervo,
            ConexaoBanco banco
    ) throws Exception {

        Livro livro = new Livro(
            "O Senhor dos Aneis - Teste",
            "J. R. R. Tolkien",
            1954,
            "9788595084759",
            576
        );

        ItemAcervo cadastrado = acervo.cadastrar(livro);
        int id = cadastrado.getId();

        verificar(id > 0,
            "O livro deveria ter sido cadastrado.");

        verificar(acervo.inativar(id),
            "A inativação deveria retornar true.");

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        Optional<ItemAcervo> resultado =
            acervo.buscarPorId(id);

        verificar(resultado.isPresent(),
            "O livro deveria continuar cadastrado.");

        ItemAcervo preservado = resultado.get();

        verificar(preservado instanceof Livro,
            "O material deveria continuar sendo Livro.");

        Livro livroPreservado = (Livro) preservado;

        verificar(!livroPreservado.isAtivo(),
            "O livro deveria estar inativo.");

        verificar(!livroPreservado.isDisponivel(),
            "O livro deveria estar indisponível.");

        verificar(
            "O Senhor dos Aneis - Teste".equals(
                livroPreservado.getTitulo()
            ),
            "O título deveria ser preservado."
        );

        verificar(
            "J. R. R. Tolkien".equals(
                livroPreservado.getAutor()
            ),
            "O autor deveria ser preservado."
        );

        verificar(
            livroPreservado.getAnoPublicacao() == 1954,
            "O ano de publicação deveria ser preservado."
        );

        verificar(
            "9788595084759".equals(
                livroPreservado.getIsbn()
            ),
            "O ISBN deveria ser preservado."
        );

        verificar(
            livroPreservado.getNumeroPaginas() == 576,
            "O número de páginas deveria ser preservado."
        );

        List<ItemAcervo> todos = acervo.listarTodos();

        verificar(
            todos.size() == 1,
            "O livro inativo deveria continuar na listagem geral."
        );

        verificar(
            acervo.listarAtivos().isEmpty(),
            "Não deveria existir material ativo."
        );

        verificar(
            acervo.listarDisponiveis().isEmpty(),
            "Não deveria existir material disponível."
        );

        verificarRegistroEspecifico(banco, id);

        System.out.println(
            "OK: livro inativado sem exclusão."
        );

        System.out.println(
            "OK: título, autor e ano preservados."
        );

        System.out.println(
            "OK: ISBN e número de páginas preservados."
        );

        System.out.println(
            "OK: listagens respeitam o estado inativo."
        );

        System.out.println(
            "OK: registro específico preservado no banco."
        );
    }

    private static void verificarRegistroEspecifico(
            ConexaoBanco banco,
            int id
    ) throws Exception {

        String sql =
            "SELECT isbn, numero_paginas "
            + "FROM livro WHERE material_id = " + id;

        try (java.sql.Statement st =
                banco.getConexaoJdbc().createStatement();
             java.sql.ResultSet rs = st.executeQuery(sql)) {

            verificar(rs.next(),
                "O registro específico deveria continuar no banco.");

            verificar(
                "9788595084759".equals(rs.getString("isbn")),
                "O ISBN no banco deveria ser preservado."
            );

            verificar(
                rs.getInt("numero_paginas") == 576,
                "O número de páginas no banco deveria ser preservado."
            );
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
}
