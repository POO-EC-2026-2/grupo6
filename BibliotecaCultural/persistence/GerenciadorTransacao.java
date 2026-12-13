
package persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Gerencia transações do banco de dados.
 *
 * Não executa comandos SQL de negócio e não fecha a conexão,
 * pois ela pertence à infraestrutura de persistência.
 */
public class GerenciadorTransacao {

    private final Connection conexao;
    private boolean transacaoAtiva;

    public GerenciadorTransacao(Connection conexao) {
        this.conexao = Objects.requireNonNull(
            conexao,
            "A conexão com o banco de dados é obrigatória."
        );

        this.transacaoAtiva = false;
    }

    /**
     * Inicia uma nova transação.
     */
    public void iniciar() throws SQLException {
        if (transacaoAtiva) {
            throw new IllegalStateException(
                "Já existe uma transação em andamento."
            );
        }

        if (!conexao.getAutoCommit()) {
            throw new IllegalStateException(
                "A conexão já está em modo de transação."
            );
        }

        conexao.setAutoCommit(false);
        transacaoAtiva = true;
    }

    /**
     * Confirma todas as operações da transação atual.
     */
    public void confirmar() throws SQLException {
        validarTransacaoAtiva();

        conexao.commit();
        transacaoAtiva = false;

        conexao.setAutoCommit(true);
    }

    /**
     * Desfaz as operações da transação atual.
     */
    public void rollback() throws SQLException {
        validarTransacaoAtiva();

        conexao.rollback();
        transacaoAtiva = false;

        conexao.setAutoCommit(true);
    }

    /**
     * Informa se existe uma transação em andamento.
     */
    public boolean isTransacaoAtiva() {
        return transacaoAtiva;
    }

    private void validarTransacaoAtiva() {
        if (!transacaoAtiva) {
            throw new IllegalStateException(
                "Não existe uma transação em andamento."
            );
        }
    }
}
