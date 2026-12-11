
package repository;

import java.util.List;
import java.util.Optional;
import model.Reserva;

/**
 * Define operações específicas de persistência de reservas.
 */
public interface ReservaRepository extends Repositorio<Reserva, Integer> {

    List<Reserva> listarPorLeitor(int leitorId);

    List<Reserva> listarPorMaterial(int materialId);

    List<Reserva> listarFilaPorMaterial(int materialId);

    Optional<Reserva> buscarProximaReserva(int materialId);

    boolean existeReservaAtiva(int materialId);

    boolean existeReservaPorLeitor(int leitorId, int materialId);
}
