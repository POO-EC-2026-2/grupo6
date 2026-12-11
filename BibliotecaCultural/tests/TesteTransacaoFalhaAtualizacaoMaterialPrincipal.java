
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;

import exception.RepositorioException;
import model.ItemAcervo;
import model.Livro;
import persistence.ConexaoBanco;
import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

/**
 * Testa o rollback quando a atualização da tabela principal
 * material falha antes da atualização dos dados específicos.
 */
public class TesteTransacaoFalhaAtualizacaoMaterialPrincipal {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {
        Path arquivoTemporario = Files.createTempFile(
            "theoria-falha-material-principal-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService acervo = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarRollback(banco, acervo);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE FALHA NA TABELA PRINCIPAL PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollback(
            ConexaoBanco banco,
            AcervoService acervo
    ) throws Exception {

        Livro livro = new Livro(
            "Livro Original",
            "Autor Original",
            2020,
            "9780000000888",
            200
        );

        ItemAcervo cadastrado = acervo.cadastrar(livro);
        int id = cadastrado.getId();

        verificar(id > 0, "O livro deveria ter sido cadastrado.");

        ItemAcervo encontrado = acervo.buscarPorId(id)
            .orElseThrow(() -> new AssertionError(
                "O livro cadastrado deveria existir."
            ));

        Livro atualizado = (Livro) encontrado;

        atualizado.setTitulo("Título Alterado");
        atualizado.setAutor("Autor Alterado");
        atualizado.setAnoPublicacao(2024);
        atualizado.setIsbn("9780000000999");
        atualizado.setNumeroPaginas(450);

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            acervo.atualizar(atualizado);

        } catch (RepositorioException erro) {
            falhaDetectada = true;

            System.out.println(
                "OK: falha na atualização da tabela material detectada."
            );

        } finally {
            removerFalhaSimulada(banco);
        }

        verificar(
            falhaDetectada,
            "A falha na tabela material deveria ser detectada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada após rollback."
        );

        verificarDadosPrincipais(banco, id);
        verificarDadosEspecificos(banco, id);
        verificarDadosDominio(acervo, id);

        System.out.println("OK: dados principais preservados.");
        System.out.println("OK: dados específicos preservados.");
        System.out.println("OK: objeto de domínio preservado.");
        System.out.println("OK: transação encerrada após rollback.");
    }

    private static void verificarDadosPrincipais(
            ConexaoBanco banco,
            int id
    ) throws Exception {

        String sql =
            "SELECT titulo, autor, ano_publicacao "
            + "FROM material WHERE id = " + id;

        try (Statement statement =
                banco.getConexaoJdbc().createStatement();
             ResultSet resultado = statement.executeQuery(sql)) {

            verificar(
                resultado.next(),
                "O registro principal deveria continuar existindo."
            );

            verificar(
                "Livro Original".equals(resultado.getString("titulo")),
                "O título original deveria ser preservado."
            );

            verificar(
                "Autor Original".equals(resultado.getString("autor")),
                "O autor original deveria ser preservado."
            );

            verificar(
                resultado.getInt("ano_publicacao") == 2020,
                "O ano original deveria ser preservado."
            );
        }
    }

    private static void verificarDadosEspecificos(
            ConexaoBanco banco,
            int id
    ) throws Exception {

        String sql =
            "SELECT isbn, numero_paginas "
            + "FROM livro WHERE material_id = " + id;

        try (Statement statement =
                banco.getConexaoJdbc().createStatement();
             ResultSet resultado = statement.executeQuery(sql)) {

            verificar(
                resultado.next(),
                "O registro específico deveria continuar existindo."
            );

            verificar(
                "9780000000888".equals(resultado.getString("isbn")),
                "O ISBN original deveria ser preservado."
            );

            verificar(
                resultado.getInt("numero_paginas") == 200,
                "O número original de páginas deveria ser preservado."
            );
        }
    }

    private static void verificarDadosDominio(
            AcervoService acervo,
            int id
    ) {

        ItemAcervo preservado = acervo.buscarPorId(id)
            .orElseThrow(() -> new AssertionError(
                "O livro deveria continuar consultável."
            ));

        verificar(
            "Livro Original".equals(preservado.getTitulo()),
            "O título no domínio deveria permanecer original."
        );

        verificar(
            "Autor Original".equals(preservado.getAutor()),
            "O autor no domínio deveria permanecer original."
        );

        verificar(
            preservado.getAnoPublicacao() == 2020,
            "O ano no domínio deveria permanecer original."
        );

        verificar(
            preservado instanceof Livro,
            "O material deveria continuar sendo um livro."
        );

        Livro livroPreservado = (Livro) preservado;

        verificar(
            "9780000000888".equals(livroPreservado.getIsbn()),
            "O ISBN no domínio deveria permanecer original."
        );

        verificar(
            livroPreservado.getNumeroPaginas() == 200,
            "As páginas no domínio deveriam permanecer originais."
        );
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_atualizacao_material_principal "
            + "BEFORE UPDATE ON material "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada na tabela principal'); "
            + "END;";

        try (Statement statement =
                banco.getConexaoJdbc().createStatement()) {

            statement.execute(sql);
        }
    }

    private static void removerFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        try (Statement statement =
                banco.getConexaoJdbc().createStatement()) {

            statement.execute(
                "DROP TRIGGER IF EXISTS falha_atualizacao_material_principal"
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
