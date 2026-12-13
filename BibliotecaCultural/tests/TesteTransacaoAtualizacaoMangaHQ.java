
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;

import exception.RepositorioException;

import model.ItemAcervo;
import model.MangaHQs;

import persistence.ConexaoBanco;
import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

/**
 * Testa o rollback durante a atualização de mangás e HQs.
 *
 * Verifica a preservação dos dados comuns e específicos
 * quando ocorre uma falha na tabela manga_hq.
 */
public class TesteTransacaoAtualizacaoMangaHQ {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-atualizacao-manga-",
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
                + "ATUALIZACAO DE MANGA/HQ PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackAtualizacao(
            ConexaoBanco banco,
            AcervoService acervo
    ) throws Exception {

        MangaHQs manga = new MangaHQs(
            "Mangá Original",
            "Autor Original",
            2020,
            1,
            "Editora Original",
            "Mangá"
        );

        ItemAcervo cadastrado = acervo.cadastrar(manga);
        int id = cadastrado.getId();

        verificar(id > 0, "O mangá deveria ter sido cadastrado.");

        ItemAcervo encontrado = acervo.buscarPorId(id)
            .orElseThrow(() -> new AssertionError(
                "O mangá cadastrado deveria existir."
            ));

        MangaHQs mangaAtualizado = (MangaHQs) encontrado;

        mangaAtualizado.setTitulo("Título Alterado");
        mangaAtualizado.setAutor("Autor Alterado");
        mangaAtualizado.setAnoPublicacao(2022);
        mangaAtualizado.setVolume(5);
        mangaAtualizado.setEditora("Editora Alterada");
        mangaAtualizado.setTipo("HQ");

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            acervo.atualizar(mangaAtualizado);

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha na atualização da tabela manga_hq detectada."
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
            "Mangá Original".equals(preservado.getTitulo()),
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

        verificar(
            preservado instanceof MangaHQs,
            "O material deveria continuar sendo um mangá/HQ."
        );

        MangaHQs mangaPreservado = (MangaHQs) preservado;

        verificar(
            mangaPreservado.getVolume() == 1,
            "O volume original deveria ser preservado."
        );

        verificar(
            "Editora Original".equals(mangaPreservado.getEditora()),
            "A editora original deveria ser preservada."
        );

        verificar(
            "Mangá".equals(mangaPreservado.getTipo()),
            "O tipo original deveria ser preservado."
        );

        System.out.println(
            "OK: dados comuns do material preservados."
        );

        System.out.println(
            "OK: volume, editora e tipo preservados."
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
                "Mangá Original".equals(resultado.getString("titulo")),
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
            "SELECT volume, editora, tipo "
            + "FROM manga_hq WHERE material_id = " + id;

        try (Statement statement =
                banco.getConexaoJdbc().createStatement();
             ResultSet resultado = statement.executeQuery(sql)) {

            verificar(
                resultado.next(),
                "O registro específico deveria existir."
            );

            verificar(
                resultado.getInt("volume") == 1,
                "O volume no banco deveria permanecer original."
            );

            verificar(
                "Editora Original".equals(resultado.getString("editora")),
                "A editora no banco deveria permanecer original."
            );

            verificar(
                "Mangá".equals(resultado.getString("tipo")),
                "O tipo no banco deveria permanecer original."
            );
        }
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_atualizacao_manga "
            + "BEFORE UPDATE ON manga_hq "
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
                "DROP TRIGGER IF EXISTS falha_atualizacao_manga"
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
