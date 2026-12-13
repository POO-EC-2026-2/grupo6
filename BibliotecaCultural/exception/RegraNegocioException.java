
package exception;

/**
 * Representa violações das regras de negócio do sistema.
 *
 * Utilizada quando uma operação não pode ser realizada
 * devido às regras funcionais da biblioteca.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }

    public RegraNegocioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
