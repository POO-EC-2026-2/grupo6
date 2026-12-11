


package repository;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico das operações de persistência.
 *
 * @param <T> tipo da entidade persistida
 * @param <ID> tipo do identificador
 */
public interface Repositorio<T, ID> {

    T salvar(T entidade);

    Optional<T> buscarPorId(ID id);

    List<T> listarTodos();

    boolean atualizar(T entidade);

    boolean removerPorId(ID id);
}
