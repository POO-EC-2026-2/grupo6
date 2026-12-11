

package tests;

import com.j256.ormlite.support.DatabaseConnection;
import com.j256.ormlite.support.ConnectionSource;

import persistence.ConexaoBanco;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * Testa a inicialização do banco SQLite e a criação das tabelas.
 */
public class TesteInicializacaoBanco {

    private static final List<String> TABELAS_ESPERADAS =
        Arrays.asList(
            "leitor",
            "material",
            "livro",
            "manga_hq",
            "emprestimo",
            "reserva"
        );

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        java.nio.file.Path arquivoTemporario =
            java.nio.file.Files.createTempFile(
                "theoria-teste-",
                ".db"
            );

        try (ConexaoBanco banco = new ConexaoBanco(
                arquivoTemporario.toString())) {

            ConnectionSource fonte = banco.getConnectionSource();

            DatabaseConnection conexao =
                fonte.getReadWriteConnection();

            try {
                verificarTabelas(conexao);
                verificarChavesEstrangeiras(conexao);
            } finally {
                fonte.releaseConnection(conexao);
            }

            System.out.println(
                "Teste de inicialização do banco concluído."
            );

        } finally {
            java.nio.file.Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void verificarTabelas(
            DatabaseConnection conexao
    ) throws SQLException {

        for (String tabela : TABELAS_ESPERADAS) {

            String sql =
                "SELECT name FROM sqlite_master "
                + "WHERE type = 'table' AND name = '"
                + tabela + "'";

            try (com.j256.ormlite.support.CompiledStatement consulta =
                    conexao.compileStatement(
                        sql,
                        com.j256.ormlite.stmt.StatementBuilder
                            .StatementType.SELECT,
                        null,
                        com.j256.ormlite.field.FieldType[]::new,
                        -1
                    )) {

                com.j256.ormlite.support.DatabaseResults resultado =
                    consulta.runQuery(null);

                try {
                    if (!resultado.first()) {
                        throw new AssertionError(
                            "Tabela não foi criada: " + tabela
                        );
                    }
                } finally {
                    resultado.close();
                }
            }
        }
    }

    private static void verificarChavesEstrangeiras(
            DatabaseConnection conexao
    ) throws SQLException {

        try (com.j256.ormlite.support.CompiledStatement consulta =
                conexao.compileStatement(
                    "PRAGMA foreign_keys",
                    com.j256.ormlite.stmt.StatementBuilder
                        .StatementType.SELECT,
                    null,
                    com.j256.ormlite.field.FieldType[]::new,
                    -1
                )) {

            com.j256.ormlite.support.DatabaseResults resultado =
                consulta.runQuery(null);

            try {
                if (!resultado.first() || resultado.getInt(0) != 1) {
                    throw new AssertionError(
                        "Chaves estrangeiras não estão habilitadas."
                    );
                }
            } finally {
                resultado.close();
            }
        }
    }
}

