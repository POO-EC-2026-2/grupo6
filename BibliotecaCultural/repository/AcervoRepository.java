
package repository;

import java.util.List;
import model.ItemAcervo;

/**
 * Define operações específicas de persistência do acervo.
 */
public interface AcervoRepository extends Repository<ItemAcervo, Integer> {

    List<ItemAcervo> buscarPorTitulo(String titulo);

    List<ItemAcervo> listarDisponiveis();

    List<ItemAcervo> listarAtivos();

    boolean inativar(int id);
}
