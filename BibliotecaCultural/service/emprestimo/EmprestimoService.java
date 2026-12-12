


package service.emprestimo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import exception.RegraNegocioException;
import exception.RepositorioException;

import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Reserva;
import model.StatusEmprestimo;
import model.StatusReserva;

import persistence.GerenciadorTransacao;

import repository.AcervoRepository;
import repository.EmprestimoRepository;
import repository.LeitorRepository;
import repository.ReservaRepository;

/**
 * Serviço responsável pelas regras de negócio dos empréstimos.
 *
 * Centraliza cadastro, devolução, renovação e consultas,
 * coordenando as alterações relacionadas em uma única transação.
 */
public class EmprestimoService {

    private static final int LIMITE_EMPRESTIMOS = 4;

    private final EmprestimoRepository emprestimoRepository;
    private final LeitorRepository leitorRepository;
    private final AcervoRepository acervoRepository;
    private final ReservaRepository reservaRepository;
    private final GerenciadorTransacao gerenciadorTransacao;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            LeitorRepository leitorRepository,
            AcervoRepository acervoRepository,
            ReservaRepository reservaRepository,
            GerenciadorTransacao gerenciadorTransacao
    ) {

        if (emprestimoRepository == null
                || leitorRepository == null
                || acervoRepository == null
                || reservaRepository == null
                || gerenciadorTransacao == null) {
            throw new IllegalArgumentException(
                "Todos os repositórios e o gerenciador de transações "
                + "são obrigatórios."
            );
        }

        this.emprestimoRepository = emprestimoRepository;
        this.leitorRepository = leitorRepository;
        this.acervoRepository = acervoRepository;
        this.reservaRepository = reservaRepository;
        this.gerenciadorTransacao = gerenciadorTransacao;
    }

    /**
     * Realiza um empréstimo respeitando as regras da biblioteca.
     */
    public Emprestimo realizarEmprestimo(
            int leitorId,
            int materialId,
            LocalDate dataEmprestimo
    ) {

        validarId(leitorId, "leitor");
        validarId(materialId, "material");

        if (dataEmprestimo == null) {
            throw new IllegalArgumentException(
                "A data do empréstimo é obrigatória."
            );
        }

        return executarEmTransacao(() -> {

            Leitor leitor = leitorRepository.buscarPorId(leitorId)
                .orElseThrow(() -> new RegraNegocioException(
                    "Leitor não encontrado."
                ));

            if (!leitor.isAtivo()) {
                throw new RegraNegocioException(
                    "Leitores inativos não podem realizar empréstimos."
                );
            }

            ItemAcervo material = acervoRepository.buscarPorId(materialId)
                .orElseThrow(() -> new RegraNegocioException(
                    "Material não encontrado."
                ));

            if (!material.isAtivo()) {
                throw new RegraNegocioException(
                    "Materiais inativos não podem ser emprestados."
                );
            }

            if (emprestimoRepository.contarAtivosPorLeitor(leitorId)
                    >= LIMITE_EMPRESTIMOS) {
                throw new RegraNegocioException(
                    "O leitor já atingiu o limite de quatro "
                    + "empréstimos simultâneos."
                );
            }

            if (emprestimoRepository.existeEmprestimoAtivo(materialId)) {
                throw new RegraNegocioException(
                    "O material já possui um empréstimo ativo."
                );
            }

            /*
             * Primeiro verifica se existe uma reserva válida.
             * A reserva DISPONIVEL autoriza somente seu titular
             * a retirar o material.
             */
            Optional<Reserva> proximaReserva =
                reservaRepository.buscarProximaReserva(materialId);

            boolean possuiReservaAutorizada = false;

            if (proximaReserva.isPresent()) {

                Reserva reserva = proximaReserva.get();

                if (reserva.getStatus() != StatusReserva.DISPONIVEL) {
                    throw new RegraNegocioException(
                        "O material ainda não foi disponibilizado "
                        + "para retirada da próxima reserva."
                    );
                }

                if (reserva.getLeitor().getId() != leitorId) {
                    throw new RegraNegocioException(
                        "O material está reservado para outro leitor."
                    );
                }

                possuiReservaAutorizada = true;
            }

            /*
             * Materiais indisponíveis só podem ser emprestados
             * quando existe uma reserva DISPONIVEL pertencente
             * ao próprio leitor.
             */
            if (!material.isDisponivel()
                    && !possuiReservaAutorizada) {
                throw new RegraNegocioException(
                    "O material não está disponível para empréstimo."
                );
            }

            /*
             * Após validar a autorização, a reserva é atendida.
             */
            if (possuiReservaAutorizada) {

                Reserva reserva = proximaReserva.get();

                reserva.setStatus(StatusReserva.ATENDIDA);

                if (!reservaRepository.atualizar(reserva)) {
                    throw new RepositorioException(
                        "Não foi possível atualizar a reserva atendida."
                    );
                }
            }

            LocalDate dataPrevista = dataEmprestimo.plusDays(
                material.calcularPrazoDevolucao()
            );

            Emprestimo emprestimo = new Emprestimo(
                leitor,
                material,
                dataEmprestimo,
                dataPrevista
            );

            Emprestimo salvo =
                emprestimoRepository.salvar(emprestimo);

            material.setDisponivel(false);

            if (!acervoRepository.atualizar(material)) {
                throw new RepositorioException(
                    "Não foi possível atualizar a disponibilidade "
                    + "do material."
                );
            }

            return salvo;

        }, "Não foi possível realizar o empréstimo.");
    }

    /**
     * Registra a devolução de um empréstimo.
     */
    public Emprestimo registrarDevolucao(
            int emprestimoId,
            LocalDate dataDevolucao
    ) {

        validarId(emprestimoId, "empréstimo");

        if (dataDevolucao == null) {
            throw new IllegalArgumentException(
                "A data da devolução é obrigatória."
            );
        }

        return executarEmTransacao(() -> {

            Emprestimo emprestimo =
                buscarEmprestimoObrigatorio(emprestimoId);

            if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
                throw new RegraNegocioException(
                    "Este empréstimo já foi devolvido."
                );
            }

            if (dataDevolucao.isBefore(
                    emprestimo.getDataEmprestimo())) {
                throw new RegraNegocioException(
                    "A devolução não pode ser anterior "
                    + "à data do empréstimo."
                );
            }

            ItemAcervo material = carregarMaterialObrigatorio(
                emprestimo.getMaterial().getId()
            );

            emprestimo.setDataDevolucao(dataDevolucao);
            emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);

            if (!emprestimoRepository.atualizar(emprestimo)) {
                throw new RepositorioException(
                    "Não foi possível registrar a devolução."
                );
            }

            Optional<Reserva> proximaReserva =
                reservaRepository.buscarProximaReserva(
                    material.getId()
                );

            if (proximaReserva.isPresent()) {

                Reserva reserva = proximaReserva.get();

                if (reserva.getStatus() == StatusReserva.AGUARDANDO) {
                    reserva.setStatus(StatusReserva.DISPONIVEL);

                    if (!reservaRepository.atualizar(reserva)) {
                        throw new RepositorioException(
                            "Não foi possível liberar a reserva seguinte."
                        );
                    }
                }

                material.setDisponivel(false);

            } else {
                material.setDisponivel(true);
            }

            if (!acervoRepository.atualizar(material)) {
                throw new RepositorioException(
                    "Não foi possível atualizar a disponibilidade "
                    + "do material após a devolução."
                );
            }

            return emprestimo;

        }, "Não foi possível registrar a devolução.");
    }

    /**
     * Renova um empréstimo respeitando os limites e bloqueios.
     */
    public Emprestimo renovarEmprestimo(
            int emprestimoId,
            LocalDate novaDataPrevista
    ) {

        validarId(emprestimoId, "empréstimo");

        if (novaDataPrevista == null) {
            throw new IllegalArgumentException(
                "A nova data prevista é obrigatória."
            );
        }

        return executarEmTransacao(() -> {

            Emprestimo emprestimo =
                buscarEmprestimoObrigatorio(emprestimoId);

            if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
                throw new RegraNegocioException(
                    "Empréstimos devolvidos não podem ser renovados."
                );
            }

            if (emprestimo.isAtrasado(LocalDate.now())) {
                throw new RegraNegocioException(
                    "Empréstimos atrasados não podem ser renovados."
                );
            }

            if (emprestimo.getQuantidadeRenovacoes() >= 2) {
                throw new RegraNegocioException(
                    "O limite de duas renovações foi atingido."
                );
            }

            if (!novaDataPrevista.isAfter(
                    emprestimo.getDataPrevistaDevolucao())) {
                throw new RegraNegocioException(
                    "A nova data deve ser posterior à data prevista atual."
                );
            }

            int materialId = emprestimo.getMaterial().getId();
            int leitorId = emprestimo.getLeitor().getId();

            /*
             * Verifica primeiro a próxima reserva.
             *
             * A reserva DISPONIVEL não aparece na fila de espera,
             * pois listarFilaPorMaterial retorna somente AGUARDANDO.
             * Mesmo assim, ela representa uma autorização válida
             * de retirada e deve bloquear a renovação de outro leitor.
             */
            Optional<Reserva> proximaReserva =
                reservaRepository.buscarProximaReserva(materialId);

            if (proximaReserva.isPresent()) {

                Reserva reserva = proximaReserva.get();

                boolean reservaDisponibilizadaParaOutroLeitor =
                    reserva.getStatus() == StatusReserva.DISPONIVEL
                    && reserva.getLeitor().getId() != leitorId;

                if (reservaDisponibilizadaParaOutroLeitor) {
                    throw new RegraNegocioException(
                        "A renovação foi bloqueada porque outro "
                        + "leitor possui uma reserva válida."
                    );
                }
            }

            /*
             * Mantém a verificação das reservas AGUARDANDO
             * de outros leitores, respeitando a fila FIFO.
             */
            List<Reserva> fila =
                reservaRepository.listarFilaPorMaterial(materialId);

            for (Reserva reserva : fila) {

                boolean reservaValida =
                    reserva.getStatus() == StatusReserva.AGUARDANDO
                    || reserva.getStatus() == StatusReserva.DISPONIVEL;

                boolean pertenceAOutroLeitor =
                    reserva.getLeitor().getId() != leitorId;

                if (reservaValida && pertenceAOutroLeitor) {
                    throw new RegraNegocioException(
                        "A renovação foi bloqueada porque outro "
                        + "leitor possui uma reserva válida."
                    );
                }
            }

            emprestimo.setDataPrevistaDevolucao(novaDataPrevista);
            emprestimo.incrementarRenovacoes();

            if (!emprestimoRepository.atualizar(emprestimo)) {
                throw new RepositorioException(
                    "Não foi possível atualizar a renovação."
                );
            }

            return emprestimo;

        }, "Não foi possível renovar o empréstimo.");
    }

    /**
     * Busca um empréstimo pelo identificador.
     */
    public Optional<Emprestimo> buscarEmprestimoPorId(int id) {
        validarId(id, "empréstimo");
        return emprestimoRepository.buscarPorId(id);
    }

    /**
     * Lista os empréstimos de um leitor.
     */
    public List<Emprestimo> listarEmprestimosPorLeitor(int leitorId) {
        validarId(leitorId, "leitor");
        return emprestimoRepository.listarPorLeitor(leitorId);
    }

    /**
     * Lista todos os empréstimos ativos.
     */
    public List<Emprestimo> listarEmprestimosAtivos() {
        return emprestimoRepository.listarAtivos();
    }

    /**
     * Lista empréstimos atrasados.
     */
    public List<Emprestimo> listarEmprestimosAtrasados(
            LocalDate dataReferencia
    ) {

        if (dataReferencia == null) {
            throw new IllegalArgumentException(
                "A data de referência é obrigatória."
            );
        }

        return emprestimoRepository.listarAtrasados(dataReferencia);
    }

    /**
     * Consulta o histórico completo de empréstimos de um leitor.
     */
    public List<Emprestimo> consultarHistoricoPorLeitor(int leitorId) {
        validarId(leitorId, "leitor");
        return emprestimoRepository.listarPorLeitor(leitorId);
    }

    /**
     * Consulta o histórico completo de empréstimos de um material.
     */
    public List<Emprestimo> consultarHistoricoPorMaterial(
            int materialId
    ) {
        validarId(materialId, "material");
        return emprestimoRepository.listarPorMaterial(materialId);
    }

    private Emprestimo buscarEmprestimoObrigatorio(int id) {
        return emprestimoRepository.buscarPorId(id)
            .orElseThrow(() -> new RegraNegocioException(
                "Empréstimo não encontrado."
            ));
    }

    private ItemAcervo carregarMaterialObrigatorio(int id) {
        return acervoRepository.buscarPorId(id)
            .orElseThrow(() -> new RegraNegocioException(
                "Material associado ao empréstimo não encontrado."
            ));
    }

    /**
     * Executa uma operação com commit ou rollback.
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

