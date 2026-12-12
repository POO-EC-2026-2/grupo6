
package exception;

/**
 * Representa falhas ocorridas durante operações de persistência.
 *
 * Encapsula erros de infraestrutura, como problemas de conexão,
 * consultas, gravações e operações no banco de dados.
 */
public class RepositorioException extends RuntimeException {

    public RepositorioException(String mensagem) {
        super(mensagem);
    }

    public RepositorioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public RepositorioException(Throwable causa) {
        super("Ocorreu um erro durante a operação de persistência.", causa);
    }
}
