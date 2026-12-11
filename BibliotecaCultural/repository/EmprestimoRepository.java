

package repository;

import java.time.LocalDate;
import java.util.List;
import model.Emprestimo;

/**
 * Define operações específicas de persistência de empréstimos.
 */
public interface EmprestimoRepository extends Repositorio<Emprestimo, Integer> {

    List<Emprestimo> listarPorLeitor(int leitorId);

    List<Emprestimo> listarAtivos();

    List<Emprestimo> listarAtrasados(LocalDate dataReferencia);

    List<Emprestimo> listarPorMaterial(int materialId);

    int contarAtivosPorLeitor(int leitorId);

    boolean existeEmprestimoAtivo(int materialId);
}
