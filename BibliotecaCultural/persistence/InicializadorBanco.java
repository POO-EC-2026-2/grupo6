
package persistence;

import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;

import model.Leitor;

/**
 * Responsável pela criação das tabelas do banco de dados.
 *
 * As tabelas são criadas na ordem das dependências
 * para respeitar os relacionamentos de chave estrangeira.
 */
public final class InicializadorBanco {

    private InicializadorBanco() {
    }

    /**
     * Cria todas as tabelas caso ainda não existam.
     *
     * A operação não apaga dados de tabelas já existentes.
     *
     * @param connectionSource fonte de conexão do ORMLite
     * @throws SQLException caso ocorra erro na criação das tabelas
     */
    public static void criarTabelas(
            ConnectionSource connectionSource
    ) throws SQLException {

        if (connectionSource == null) {
            throw new IllegalArgumentException(
                "A fonte de conexão é obrigatória."
            );
        }

        // Tabela de leitores.
        TableUtils.createTableIfNotExists(
            connectionSource,
            Leitor.class
        );

        // Tabela principal dos materiais.
        TableUtils.createTableIfNotExists(
            connectionSource,
            MaterialRegistro.class
        );

        // Tabelas específicas dos tipos de material.
        TableUtils.createTableIfNotExists(
            connectionSource,
            LivroRegistro.class
        );

        TableUtils.createTableIfNotExists(
            connectionSource,
            MangaHQRegistro.class
        );

        // Tabelas de circulação.
        TableUtils.createTableIfNotExists(
            connectionSource,
            EmprestimoRegistro.class
        );

        TableUtils.createTableIfNotExists(
            connectionSource,
            ReservaRegistro.class
        );
    }
}
