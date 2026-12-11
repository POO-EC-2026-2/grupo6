
package repository;

import java.util.List;
import model.Emprestimo;

/**
 * Define operações específicas de persistência de empréstimos.
 */
public interface EmprestimoRepository extends Repository<Emprestimo, Integer> {

    List<Emprestimo> listarPorLeitor(int leitorId);

    List<Emprestimo> listarAtivos();

    List<Emprestimo> listarAtrasados();

    List<Emprestimo> listarPorMaterial(int materialId);

    int contarAtivosPorLeitor(int leitorId);

    boolean existeEmprestimoAtivo(int materialId);
}
