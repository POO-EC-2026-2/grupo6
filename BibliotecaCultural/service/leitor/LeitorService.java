
package service.leitor;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import exception.RegraNegocioException;
import exception.RepositorioException;
import model.Leitor;
import persistence.GerenciadorTransacao;
import repository.LeitorRepository;

/**
 * Serviço responsável pelas operações de negócio dos leitores.
 *
 * Centraliza cadastro, consulta, atualização e inativação,
 * além de controlar as transações de persistência.
 */
public class LeitorService {

    private final LeitorRepository repositorio;
    private final GerenciadorTransacao transacao;

    public LeitorService(
            LeitorRepository repositorio,
            GerenciadorTransacao transacao
    ) {
        if (repositorio == null) {
            throw new IllegalArgumentException(
                "O repositório de leitores é obrigatório."
            );
        }

        if (transacao == null) {
            throw new IllegalArgumentException(
                "O gerenciador de transações é obrigatório."
            );
        }

        this.repositorio = repositorio;
        this.transacao = transacao;
    }

    /**
     * Cadastra um novo leitor.
     */
    public Leitor cadastrar(String nome, String email) {
        Leitor leitor = new Leitor(nome, email);

        return executarEmTransacao(
            () -> {
                if (repositorio.buscarPorEmail(leitor.getEmail()).isPresent()) {
                    throw new RegraNegocioException(
                        "Já existe um leitor cadastrado com este e-mail."
                    );
                }

                return repositorio.salvar(leitor);
            },
            "Não foi possível cadastrar o leitor."
        );
    }

    /**
     * Busca um leitor pelo identificador.
     */
    public Optional<Leitor> buscarPorId(int id) {
        validarId(id);
        return repositorio.buscarPorId(id);
    }

    /**
     * Busca um leitor pelo e-mail.
     */
    public Optional<Leitor> buscarPorEmail(String email) {
        String emailNormalizado = normalizarEmail(email);
        return repositorio.buscarPorEmail(emailNormalizado);
    }

    /**
     * Lista todos os leitores cadastrados.
     */
    public List<Leitor> listarTodos() {
        return repositorio.listarTodos();
    }

    /**
     * Lista somente os leitores ativos.
     */
    public List<Leitor> listarAtivos() {
        return repositorio.listarAtivos();
    }

    /**
     * Atualiza os dados de um leitor.
     */
    public boolean atualizar(Leitor leitor) {
        if (leitor == null) {
            throw new IllegalArgumentException(
                "O leitor não pode ser nulo."
            );
        }

        validarId(leitor.getId());

        return executarEmTransacao(
            () -> {
                Optional<Leitor> existente =
                    repositorio.buscarPorEmail(leitor.getEmail());

                if (existente.isPresent()
                        && existente.get().getId() != leitor.getId()) {
                    throw new RegraNegocioException(
                        "Este e-mail já pertence a outro leitor."
                    );
                }

                return repositorio.atualizar(leitor);
            },
            "Não foi possível atualizar o leitor."
        );
    }

    /**
     * Inativa um leitor sem excluir seu registro.
     */
    public boolean inativar(int leitorId) {
        validarId(leitorId);

        return executarEmTransacao(
            () -> repositorio.removerPorId(leitorId),
            "Não foi possível inativar o leitor."
        );
    }

    /**
     * Executa uma operação garantindo commit ou rollback.
     */
    private <T> T executarEmTransacao(
            OperacaoTransacional<T> operacao,
            String mensagemErro
    ) {
        try {
            transacao.iniciar();

            T resultado = operacao.executar();

            transacao.confirmar();

            return resultado;

        } catch (Exception erro) {

            if (transacao.isTransacaoAtiva()) {
                try {
                    transacao.rollback();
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
     * Valida o identificador do leitor.
     */
    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "O ID do leitor deve ser positivo."
            );
        }
    }

    /**
     * Normaliza e valida o e-mail informado.
     */
    private String normalizarEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "O e-mail do leitor é obrigatório."
            );
        }

        return new Leitor("Validação", email).getEmail();
    }

    /**
     * Representa uma operação executada dentro da transação.
     */
    private interface OperacaoTransacional<T> {
        T executar() throws Exception;
    }
}

