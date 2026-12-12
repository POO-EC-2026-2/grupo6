

package repository;

import java.util.List;
import model.ItemAcervo;

/**
 * Define operações específicas de persistência do acervo.
 */
public interface AcervoRepository extends Repositorio<ItemAcervo, Integer> {

    List<ItemAcervo> buscarPorTitulo(String termo);

    List<ItemAcervo> listarDisponiveis();

    List<ItemAcervo> listarAtivos();

    /** Atualiza apenas a disponibilidade, sem reativar material inativo. */
    default boolean atualizarDisponibilidade(int materialId, boolean disponivel) {
        java.util.Optional<ItemAcervo> encontrado = buscarPorId(materialId);
        if (!encontrado.isPresent()) return false;
        ItemAcervo material = encontrado.get();
        material.setDisponivel(material.isAtivo() && disponivel);
        return atualizar(material);
    }

    boolean inativar(int materialId);
}
