
package controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import model.Emprestimo;
import model.Reserva;

import service.emprestimo.EmprestimoService;
import service.reserva.ReservaService;

/**
 * Controller responsável pelas operações de circulação.
 *
 * Encaminha as solicitações de empréstimos e reservas
 * para os respectivos serviços, sem implementar regras
 * de negócio nesta camada.
 */
public class CirculacaoController {

    private final EmprestimoService emprestimoService;
    private final ReservaService reservaService;

    public CirculacaoController(
            EmprestimoService emprestimoService,
            ReservaService reservaService
    ) {

        if (emprestimoService == null || reservaService == null) {
            throw new IllegalArgumentException(
                "Os serviços de empréstimo e reserva são obrigatórios."
            );
        }

        this.emprestimoService = emprestimoService;
        this.reservaService = reservaService;
    }

    // =========================
    // OPERAÇÕES DE EMPRÉSTIMO
    // =========================

    public Emprestimo realizarEmprestimo(
            int leitorId,
            int materialId,
            LocalDate dataEmprestimo
    ) {
        return emprestimoService.realizarEmprestimo(
            leitorId,
            materialId,
            dataEmprestimo
        );
    }

    public Emprestimo registrarDevolucao(
            int emprestimoId,
            LocalDate dataDevolucao
    ) {
        return emprestimoService.registrarDevolucao(
            emprestimoId,
            dataDevolucao
        );
    }

    public Emprestimo renovarEmprestimo(
            int emprestimoId,
            LocalDate novaDataPrevista
    ) {
        return emprestimoService.renovarEmprestimo(
            emprestimoId,
            novaDataPrevista
        );
    }

    public Optional<Emprestimo> buscarEmprestimoPorId(int id) {
        return emprestimoService.buscarEmprestimoPorId(id);
    }

    public List<Emprestimo> listarEmprestimosPorLeitor(int leitorId) {
        return emprestimoService.listarEmprestimosPorLeitor(leitorId);
    }

    public List<Emprestimo> listarEmprestimosAtivos() {
        return emprestimoService.listarEmprestimosAtivos();
    }

    public List<Emprestimo> listarEmprestimosAtrasados(
            LocalDate dataReferencia
    ) {
        return emprestimoService.listarEmprestimosAtrasados(dataReferencia);
    }

    public List<Emprestimo> consultarHistoricoPorLeitor(int leitorId) {
        return emprestimoService.consultarHistoricoPorLeitor(leitorId);
    }

    public List<Emprestimo> consultarHistoricoPorMaterial(int materialId) {
        return emprestimoService.consultarHistoricoPorMaterial(materialId);
    }

    // =========================
    // OPERAÇÕES DE RESERVA
    // =========================

    public Reserva realizarReserva(
            int leitorId,
            int materialId,
            LocalDate dataSolicitacao
    ) {
        return reservaService.realizarReserva(
            leitorId,
            materialId,
            dataSolicitacao
        );
    }

    public void cancelarReserva(int reservaId) {
        reservaService.cancelarReserva(reservaId);
    }

    public Optional<Reserva> buscarReservaPorId(int id) {
        return reservaService.buscarReservaPorId(id);
    }

    public List<Reserva> listarReservasPorLeitor(int leitorId) {
        return reservaService.listarReservasPorLeitor(leitorId);
    }

    public List<Reserva> listarReservasPorMaterial(int materialId) {
        return reservaService.listarReservasPorMaterial(materialId);
    }

    public List<Reserva> consultarFila(int materialId) {
        return reservaService.consultarFila(materialId);
    }

    public Optional<Reserva> consultarProximaReserva(int materialId) {
        return reservaService.consultarProximaReserva(materialId);
    }
}
