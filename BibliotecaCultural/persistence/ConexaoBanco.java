package persistence;

import com.j256.ormlite.jdbc.JdbcSingleConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Centraliza a conexão SQLite utilizada pelo sistema.
 *
 * A mesma conexão JDBC é compartilhada pelo ORMLite
 * e pelo GerenciadorTransacao.
 *
 * As tabelas são inicializadas automaticamente na abertura.
 */
public class ConexaoBanco implements AutoCloseable {

    private static final String DRIVER_SQLITE = "org.sqlite.JDBC";

    private static final String CAMINHO_PADRAO =
        "dados/theoria.db";

    private final String caminhoBanco;
    private final Connection conexao;
    private final JdbcSingleConnectionSource connectionSource;
    private final GerenciadorTransacao gerenciadorTransacao;

    /**
     * Inicializa o banco no caminho padrão.
     */
    public ConexaoBanco() throws SQLException, IOException {
        this(CAMINHO_PADRAO);
    }

    /**
     * Inicializa o banco em um caminho informado.
     *
     * @param caminhoBanco caminho do arquivo SQLite
     */
    public ConexaoBanco(String caminhoBanco)
            throws SQLException, IOException {

        if (caminhoBanco == null || caminhoBanco.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "O caminho do banco de dados é obrigatório."
            );
        }

        Path arquivoBanco = Paths.get(caminhoBanco)
            .toAbsolutePath()
            .normalize();

        Path diretorio = arquivoBanco.getParent();

        if (diretorio != null) {
            Files.createDirectories(diretorio);
        }

        this.caminhoBanco = arquivoBanco.toString();

        try {
            Class.forName(DRIVER_SQLITE);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Driver JDBC do SQLite não encontrado.",
                e
            );
        }

        Connection conexaoAberta = DriverManager.getConnection(
            "jdbc:sqlite:" + this.caminhoBanco
        );

        JdbcSingleConnectionSource fonteAberta = null;

        try {
            configurarSQLite(conexaoAberta);

            fonteAberta = new JdbcSingleConnectionSource(
                "jdbc:sqlite:" + this.caminhoBanco,
                conexaoAberta
            );

            // Cria as tabelas antes de disponibilizar a conexão.
            InicializadorBanco.criarTabelas(fonteAberta);

            this.conexao = conexaoAberta;
            this.connectionSource = fonteAberta;

            this.gerenciadorTransacao =
                new GerenciadorTransacao(conexaoAberta);

        } catch (SQLException | RuntimeException e) {

           try {
               if (fonteAberta != null) {
                   fonteAberta.close();
               }
           } catch (Exception erroFechamento) {
               e.addSuppressed(erroFechamento);
           }

           try {
               if (!conexaoAberta.isClosed()) {
                   conexaoAberta.close();
               }
           } catch (SQLException erroFechamento) {
               e.addSuppressed(erroFechamento);
           }

           throw e;
        }
    }

    /**
     * Configura opções necessárias do SQLite
     * na própria conexão compartilhada.
     */
    private void configurarSQLite(Connection conexao)
            throws SQLException {

        try (Statement statement = conexao.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }
    }

    /**
     * Disponibiliza a conexão JDBC compartilhada.
     *
     * Não fechar esta conexão diretamente.
     * Seu ciclo de vida é controlado por ConexaoBanco.
     */
    public Connection getConexaoJdbc() {
        return conexao;
    }

    /**
     * Disponibiliza a fonte de conexão utilizada pelo ORMLite.
     */
    public ConnectionSource getConnectionSource() {
        return connectionSource;
    }

    /**
     * Disponibiliza o gerenciador de transações
     * associado à mesma conexão do ORMLite.
     */
    public GerenciadorTransacao getGerenciadorTransacao() {
        return gerenciadorTransacao;
    }

    /**
     * Retorna o caminho absoluto do banco de dados.
     */
    public String getCaminhoBanco() {
        return caminhoBanco;
    }

    /**
     * Fecha a fonte de conexão e libera a conexão JDBC.
     */
    @Override
    public void close() throws Exception {
        try {  
            connectionSource.close();  
        } finally {
            if (!conexao.isClosed()) {  
                conexao.close();    
            }
        }
    }
}
