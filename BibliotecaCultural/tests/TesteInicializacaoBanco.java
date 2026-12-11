
package tests;

import persistence.ConexaoBanco;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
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

        Path arquivoTemporario = Files.createTempFile(
            "theoria-teste-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                Connection conexao =
                    banco.getGerenciadorTransacao()
                        .getConexao();

                verificarTabelas(conexao);
                verificarChavesEstrangeiras(conexao);
            }

            System.out.println(
                "Teste de inicialização do banco concluído."
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void verificarTabelas(
            Connection conexao
    ) throws Exception {

        for (String tabela : TABELAS_ESPERADAS) {

            String sql =
                "SELECT name FROM sqlite_master "
                + "WHERE type = 'table' AND name = ?";

            try (java.sql.PreparedStatement statement =
                    conexao.prepareStatement(sql)) {

                statement.setString(1, tabela);

                try (ResultSet resultado = statement.executeQuery()) {

                    if (!resultado.next()) {
                        throw new AssertionError(
                            "Tabela não foi criada: " + tabela
                        );
                    }
                }
            }
        }

        System.out.println(
            "Todas as seis tabelas foram criadas."
        );
    }

    private static void verificarChavesEstrangeiras(
            Connection conexao
    ) throws Exception {

        try (Statement statement = conexao.createStatement();
             ResultSet resultado = statement.executeQuery(
                 "PRAGMA foreign_keys"
             )) {

            if (!resultado.next() || resultado.getInt(1) != 1) {
                throw new AssertionError(
                    "Chaves estrangeiras não estão habilitadas."
                );
            }
        }

        System.out.println(
            "Chaves estrangeiras estão habilitadas."
        );
    }
}
