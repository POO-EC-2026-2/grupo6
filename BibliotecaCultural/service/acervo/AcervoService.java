

package service.acervo;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import exception.RepositorioException;
import model.ItemAcervo;
import persistence.GerenciadorTransacao;
import repository.AcervoRepository;

/**
 * Serviço responsável pelas operações de negócio do acervo.
 *
 * Centraliza o controle das transações que envolvem
 * a tabela principal de materiais e suas tabelas específicas.
 */
public class AcervoService {

    private final AcervoRepository repositorio;
    private final GerenciadorTransacao transacao;

    public AcervoService(
            AcervoRepository repositorio,
            GerenciadorTransacao transacao
    ) {
        if (repositorio == null) {
            throw new IllegalArgumentException(
                "O repositório do acervo é obrigatório."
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
     * Cadastra um material e seu registro específico
     * em uma única transação.
     */
    public ItemAcervo cadastrar(ItemAcervo material) {
        if (material == null) {
            throw new IllegalArgumentException(
                "O material não pode ser nulo."
            );
        }

        return executarEmTransacao(
            () -> repositorio.salvar(material),
            "Não foi possível cadastrar o material."
        );
    }

    /**
     * Busca um material pelo ID.
     */
    public Optional<ItemAcervo> buscarPorId(int id) {
        validarId(id);
        return repositorio.buscarPorId(id);
    }

    /**
     * Lista todos os materiais cadastrados.
     */
    public List<ItemAcervo> listarTodos() {
        return repositorio.listarTodos();
    }

    /**
     * Lista somente materiais ativos.
     */
    public List<ItemAcervo> listarAtivos() {
        return repositorio.listarAtivos();
    }

    /**
     * Lista materiais ativos e disponíveis.
     */
    public List<ItemAcervo> listarDisponiveis() {
        return repositorio.listarDisponiveis();
    }

    /**
     * Pesquisa materiais pelo título.
     */
    public List<ItemAcervo> buscarPorTitulo(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Informe um termo para a pesquisa."
            );
        }

        return repositorio.buscarPorTitulo(termo);
    }

    /**
     * Atualiza os dados de um material em uma única transação.
     */
    public boolean atualizar(ItemAcervo material) {
        if (material == null) {
            throw new IllegalArgumentException(
                "O material não pode ser nulo."
            );
        }

        validarId(material.getId());

        return executarEmTransacao(
            () -> repositorio.atualizar(material),
            "Não foi possível atualizar o material."
        );
    }

    /**
     * Inativa um material sem apagar seu histórico.
     */
    public boolean inativar(int id) {
        validarId(id);

        return executarEmTransacao(
            () -> repositorio.inativar(id),
            "Não foi possível inativar o material."
        );
    }

    /**
     * Alias para manter a operação de remoção lógica
     * disponível com um nome mais genérico.
     */
    public boolean remover(int id) {
        return inativar(id);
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
     * Valida identificadores de materiais.
     */
    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }
    }

    /**
     * Representa uma operação executada dentro da transação.
     */
    private interface OperacaoTransacional<T> {
        T executar() throws Exception;
    }
}
