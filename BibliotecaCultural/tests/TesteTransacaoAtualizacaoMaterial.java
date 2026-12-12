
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
 * Testa o rollback durante a atualização de materiais.
 *
 * Verifica se os dados comuns e específicos são preservados
 * quando ocorre uma falha na atualização da tabela livro.
 */
public class TesteTransacaoAtualizacaoMaterial {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-atualizacao-material-",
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

                testarRollbackAtualizacao(banco, acervo);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE ROLLBACK DA "
                + "ATUALIZACAO DE MATERIAL PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackAtualizacao(
            ConexaoBanco banco,
            AcervoService acervo
    ) throws Exception {

        Livro livro = new Livro(
            "Livro Original",
            "Autor Original",
            2020,
            "9780000000666",
            250
        );

        ItemAcervo cadastrado = acervo.cadastrar(livro);
        int id = cadastrado.getId();

        verificar(id > 0, "O livro deveria ter sido cadastrado.");

        ItemAcervo encontrado = acervo.buscarPorId(id)
            .orElseThrow(() -> new AssertionError(
                "O livro cadastrado deveria existir."
            ));

        Livro livroAtualizado = (Livro) encontrado;

        livroAtualizado.setTitulo("Título Alterado");
        livroAtualizado.setAutor("Autor Alterado");
        livroAtualizado.setAnoPublicacao(2022);
        livroAtualizado.setIsbn("9780000000777");
        livroAtualizado.setNumeroPaginas(400);

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            acervo.atualizar(livroAtualizado);

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha na atualização da tabela livro detectada."
            );

        } finally {
            removerFalhaSimulada(banco);
        }

        verificar(
            falhaDetectada,
            "A falha durante a atualização deveria ser detectada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada após rollback."
        );

        verificarDadosComunsOriginais(banco, id);
        verificarDadosEspecificosOriginais(banco, id);

        ItemAcervo preservado = acervo.buscarPorId(id)
            .orElseThrow(() -> new AssertionError(
                "O material deveria continuar cadastrado."
            ));

        verificar(
            "Livro Original".equals(preservado.getTitulo()),
            "O título original deveria ser preservado."
        );

        verificar(
            "Autor Original".equals(preservado.getAutor()),
            "O autor original deveria ser preservado."
        );

        verificar(
            preservado.getAnoPublicacao() == 2020,
            "O ano original deveria ser preservado."
        );

        Livro livroPreservado = (Livro) preservado;

        verificar(
            "9780000000666".equals(livroPreservado.getIsbn()),
            "O ISBN original deveria ser preservado."
        );

        verificar(
            livroPreservado.getNumeroPaginas() == 250,
            "O número original de páginas deveria ser preservado."
        );

        System.out.println(
            "OK: dados comuns do material preservados."
        );

        System.out.println(
            "OK: dados específicos do livro preservados."
        );

        System.out.println(
            "OK: material continua consultável."
        );

        System.out.println(
            "OK: transação encerrada após rollback."
        );
    }

    private static void verificarDadosComunsOriginais(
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
                "O registro principal deveria existir."
            );

            verificar(
                "Livro Original".equals(resultado.getString("titulo")),
                "O título no banco deveria permanecer original."
            );

            verificar(
                "Autor Original".equals(resultado.getString("autor")),
                "O autor no banco deveria permanecer original."
            );

            verificar(
                resultado.getInt("ano_publicacao") == 2020,
                "O ano no banco deveria permanecer original."
            );
        }
    }

    private static void verificarDadosEspecificosOriginais(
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
                "O registro específico do livro deveria existir."
            );

            verificar(
                "9780000000666".equals(resultado.getString("isbn")),
                "O ISBN no banco deveria permanecer original."
            );

            verificar(
                resultado.getInt("numero_paginas") == 250,
                "As páginas no banco deveriam permanecer originais."
            );
        }
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_atualizacao_livro "
            + "BEFORE UPDATE ON livro "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante atualizacao'); "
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
                "DROP TRIGGER IF EXISTS falha_atualizacao_livro"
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
