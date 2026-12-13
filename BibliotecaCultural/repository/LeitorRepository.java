

package repository;

import java.util.List;
import java.util.Optional;
import model.Leitor;

/**
 * Define operações específicas de persistência de leitores.
 */
public interface LeitorRepository extends Repositorio<Leitor, Integer> {

    Optional<Leitor> buscarPorEmail(String email);

    List<Leitor> listarAtivos();
}

