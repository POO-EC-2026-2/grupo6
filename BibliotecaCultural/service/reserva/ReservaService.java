
package service.reserva;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import exception.RegraNegocioException;
import exception.RepositorioException;

import model.ItemAcervo;
import model.Leitor;
import model.Reserva;
import model.StatusReserva;

import persistence.GerenciadorTransacao;

import repository.AcervoRepository;
import repository.EmprestimoRepository;
import repository.LeitorRepository;
import repository.ReservaRepository;

/**
 * Serviço responsável pelas regras de negócio das reservas.
 *
 * Controla cadastro, cancelamento, fila FIFO e liberação
 * de materiais, preservando o histórico das reservas.
 */
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final LeitorRepository leitorRepository;
    private final AcervoRepository acervoRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final GerenciadorTransacao gerenciadorTransacao;

    public ReservaService(
            ReservaRepository reservaRepository,
            LeitorRepository leitorRepository,
            AcervoRepository acervoRepository,
            EmprestimoRepository emprestimoRepository,
            GerenciadorTransacao gerenciadorTransacao
    ) {

        if (reservaRepository == null
                || leitorRepository == null
                || acervoRepository == null
                || emprestimoRepository == null
                || gerenciadorTransacao == null) {
            throw new IllegalArgumentException(
                "Todos os repositórios e o gerenciador "
                + "de transações são obrigatórios."
            );
        }

        this.reservaRepository = reservaRepository;
        this.leitorRepository = leitorRepository;
        this.acervoRepository = acervoRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.gerenciadorTransacao = gerenciadorTransacao;
    }

    /**
     * Registra uma reserva para um leitor e material.
     */
    public Reserva realizarReserva(
            int leitorId,
            int materialId,
            LocalDate dataSolicitacao
    ) {

        validarId(leitorId, "leitor");
        validarId(materialId, "material");

        if (dataSolicitacao == null) {
            throw new IllegalArgumentException(
                "A data da solicitação é obrigatória."
            );
        }

        return executarEmTransacao(() -> {

            Leitor leitor = leitorRepository.buscarPorId(leitorId)
                .orElseThrow(() -> new RegraNegocioException(
                    "Leitor não encontrado."
                ));

            if (!leitor.isAtivo()) {
                throw new RegraNegocioException(
                    "Leitores inativos não podem realizar reservas."
                );
            }

            ItemAcervo material =
                acervoRepository.buscarPorId(materialId)
                    .orElseThrow(() -> new RegraNegocioException(
                        "Material não encontrado."
                    ));

            if (!material.isAtivo()) {
                throw new RegraNegocioException(
                    "Materiais inativos não podem receber reservas."
                );
            }

            if (reservaRepository.existeReservaPorLeitor(
                    leitorId,
                    materialId)) {
                throw new RegraNegocioException(
                    "O leitor já possui uma reserva ativa "
                    + "para este material."
                );
            }

            Reserva reserva = new Reserva(
                leitor,
                material,
                dataSolicitacao
            );

            Reserva salva = reservaRepository.salvar(reserva);

            atualizarFilaInterno(materialId);

            return buscarReservaObrigatoria(salva.getId());

        }, "Não foi possível realizar a reserva.");
    }

    /**
     * Cancela uma reserva sem excluir seu registro.
     */
    public void cancelarReserva(int reservaId) {

        validarId(reservaId, "reserva");

        executarEmTransacao(() -> {

            Reserva reserva = buscarReservaObrigatoria(reservaId);

            if (!reservaAtiva(reserva.getStatus())) {
                throw new RegraNegocioException(
                    "A reserva não está ativa e não pode ser cancelada."
                );
            }

            reserva.setStatus(StatusReserva.CANCELADA);

            if (!reservaRepository.atualizar(reserva)) {
                throw new RepositorioException(
                    "Não foi possível cancelar a reserva."
                );
            }

            atualizarFilaInterno(
                reserva.getMaterial().getId()
            );

            return null;

        }, "Não foi possível cancelar a reserva.");
    }

    /**
     * Busca uma reserva pelo identificador.
     */
    public Optional<Reserva> buscarReservaPorId(int id) {
        validarId(id, "reserva");
        return reservaRepository.buscarPorId(id);
    }

    /**
     * Lista o histórico de reservas de um leitor.
     */
    public List<Reserva> listarReservasPorLeitor(int leitorId) {
        validarId(leitorId, "leitor");
        return reservaRepository.listarPorLeitor(leitorId);
    }

    /**
     * Lista o histórico de reservas de um material.
     */
    public List<Reserva> listarReservasPorMaterial(int materialId) {
        validarId(materialId, "material");
        return reservaRepository.listarPorMaterial(materialId);
    }

    /**
     * Consulta a fila de espera de um material.
     */
    public List<Reserva> consultarFila(int materialId) {
        validarId(materialId, "material");
        if (!acervoRepository.buscarPorId(materialId)
                .map(ItemAcervo::isAtivo).orElse(false)) {
            return java.util.Collections.emptyList();
        }
        return reservaRepository.listarFilaPorMaterial(materialId);
    }

    /**
     * Consulta a próxima reserva válida de um material.
     */
    public Optional<Reserva> consultarProximaReserva(int materialId) {
        validarId(materialId, "material");
        if (!acervoRepository.buscarPorId(materialId)
                .map(ItemAcervo::isAtivo).orElse(false)) {
            return Optional.empty();
        }
        return reservaRepository.buscarProximaReserva(materialId);
    }

    /**
     * Atualiza a fila e a disponibilidade do material.
     *
     * Se houver empréstimo ativo, nenhuma reserva será liberada.
     * Se não houver empréstimo ativo, a próxima reserva FIFO
     * será disponibilizada.
     */
    public void atualizarFila(int materialId) {

        validarId(materialId, "material");

        executarEmTransacao(() -> {
            atualizarFilaInterno(materialId);
            return null;
        }, "Não foi possível atualizar a fila de reservas.");
    }

    /**
     * Executa a atualização da fila dentro da transação atual.
     */
    private void atualizarFilaInterno(int materialId) {

        ItemAcervo material = acervoRepository.buscarPorId(materialId)
            .orElseThrow(() -> new RegraNegocioException(
                "Material não encontrado."
            ));

        if (!material.isAtivo()) {
            if (material.isDisponivel()) {
                material.setDisponivel(false);

                if (!acervoRepository.atualizarDisponibilidade(material.getId(), material.isDisponivel())) {
                    throw new RepositorioException(
                        "Não foi possível atualizar a disponibilidade "
                        + "do material inativo."
                    );
                }
            }

            return;
        }

        boolean possuiEmprestimoAtivo =
            emprestimoRepository.existeEmprestimoAtivo(materialId);

        if (possuiEmprestimoAtivo) {

            if (material.isDisponivel()) {
                material.setDisponivel(false);

                if (!acervoRepository.atualizarDisponibilidade(material.getId(), material.isDisponivel())) {
                    throw new RepositorioException(
                        "Não foi possível atualizar a disponibilidade "
                        + "do material emprestado."
                    );
                }
            }

            return;
        }

        Optional<Reserva> proxima =
            reservaRepository.buscarProximaReserva(materialId);

        if (proxima.isPresent()) {

            Reserva reserva = proxima.get();

            if (reserva.getStatus() == StatusReserva.AGUARDANDO) {

                reserva.setStatus(StatusReserva.DISPONIVEL);

                if (!reservaRepository.atualizar(reserva)) {
                    throw new RepositorioException(
                        "Não foi possível disponibilizar a próxima reserva."
                    );
                }
            }

            if (material.isDisponivel()) {
                material.setDisponivel(false);

                if (!acervoRepository.atualizarDisponibilidade(material.getId(), material.isDisponivel())) {
                    throw new RepositorioException(
                        "Não foi possível atualizar a disponibilidade "
                        + "do material reservado."
                    );
                }
            }

        } else {

            if (!material.isDisponivel()) {
                material.setDisponivel(true);

                if (!acervoRepository.atualizarDisponibilidade(material.getId(), material.isDisponivel())) {
                    throw new RepositorioException(
                        "Não foi possível liberar o material."
                    );
                }
            }
        }
    }

    /**
     * Busca uma reserva ou lança exceção de negócio.
     */
    private Reserva buscarReservaObrigatoria(int reservaId) {
        return reservaRepository.buscarPorId(reservaId)
            .orElseThrow(() -> new RegraNegocioException(
                "Reserva não encontrada."
            ));
    }

    /**
     * Verifica se o status representa uma reserva ativa.
     */
    private boolean reservaAtiva(StatusReserva status) {
        return status == StatusReserva.AGUARDANDO
            || status == StatusReserva.DISPONIVEL;
    }

    /**
     * Executa uma operação garantindo commit ou rollback.
     */
    private <T> T executarEmTransacao(
            OperacaoTransacional<T> operacao,
            String mensagemErro
    ) {

        try {
            gerenciadorTransacao.iniciar();

            T resultado = operacao.executar();

            gerenciadorTransacao.confirmar();

            return resultado;

        } catch (Exception erro) {

            if (gerenciadorTransacao.isTransacaoAtiva()) {
                try {
                    gerenciadorTransacao.rollback();
                } catch (SQLException erroRollback) {
                    erro.addSuppressed(erroRollback);
                }
            }

            if (erro instanceof RuntimeException) {
                throw (RuntimeException) erro;
            }

            throw new RepositorioException(
                mensagemErro,
                erro
            );
        }
    }

    /**
     * Valida identificadores.
     */
    private void validarId(int id, String entidade) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "O ID do " + entidade + " deve ser positivo."
            );
        }
    }

    private interface OperacaoTransacional<T> {
        T executar() throws Exception;
    }
}
