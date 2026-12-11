
package repository;

import java.util.List;
import java.util.Optional;

/**
 * Define as operações básicas de persistência
 * compartilhadas pelos repositórios do sistema.
 *
 * @param <T> tipo da entidade persistida
 * @param <ID> tipo do identificador da entidade
 */
public interface Repository<T, ID> {

    T salvar(T entidade);

    Optional<T> buscarPorId(ID id);

    List<T> listarTodos();

    boolean atualizar(T entidade);

    boolean removerPorId(ID id);
}
