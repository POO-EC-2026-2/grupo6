

package repository;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;

import exception.RepositorioException;
import model.Leitor;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação do repositório de leitores com SQLite e ORMLite.
 *
 * O controle das transações é responsabilidade da camada
 * de serviços, utilizando o GerenciadorTransacao compartilhado.
 */
public class LeitorRepositoryORMLite implements LeitorRepository {

    private final Dao<Leitor, Integer> leitorDao;

    public LeitorRepositoryORMLite(
            ConnectionSource connectionSource
    ) {

        if (connectionSource == null) {
            throw new IllegalArgumentException(
                "A fonte de conexão é obrigatória."
            );
        }

        try {
            this.leitorDao = DaoManager.createDao(
                connectionSource,
                Leitor.class
            );

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível inicializar o repositório de leitores.",
                e
            );
        }
    }

    @Override
    public Leitor salvar(Leitor entidade) {

        validarEntidade(entidade);

        try {
            leitorDao.create(entidade);
            return entidade;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível cadastrar o leitor.",
                e
            );
        }
    }

    @Override
    public Optional<Leitor> buscarPorId(Integer id) {

        validarId(id);

        try {
            return Optional.ofNullable(
                leitorDao.queryForId(id)
            );

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível consultar o leitor.",
                e
            );
        }
    }

    @Override
    public List<Leitor> listarTodos() {

        try {
            return leitorDao.queryForAll();

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os leitores.",
                e
            );
        }
    }

    /**
     * Atualiza somente os dados cadastrais.
     * O estado de atividade é preservado conforme o banco.
     */
    @Override
    public boolean atualizar(Leitor entidade) {

        validarEntidade(entidade);
        validarId(entidade.getId());

        try {
            Leitor existente =
                leitorDao.queryForId(entidade.getId());

            if (existente == null) {
                return false;
            }

            existente.setNome(entidade.getNome());
            existente.setEmail(entidade.getEmail());

            leitorDao.update(existente);
            return true;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível atualizar o leitor.",
                e
            );
        }
    }

    /**
     * A remoção é lógica para preservar o histórico
     * de empréstimos e reservas do leitor.
     */
    @Override
    public boolean removerPorId(Integer id) {

        validarId(id);

        try {
            Leitor leitor = leitorDao.queryForId(id);

            if (leitor == null || !leitor.isAtivo()) {
                return false;
            }

            leitor.setAtivo(false);
            leitorDao.update(leitor);

            return true;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível inativar o leitor.",
                e
            );
        }
    }

    @Override
    public Optional<Leitor> buscarPorEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "O e-mail é obrigatório."
            );
        }

        try {
            List<Leitor> leitores = leitorDao.queryForEq(
                "email",
                email.trim().toLowerCase()
            );

            if (leitores.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(leitores.get(0));

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível consultar o leitor pelo e-mail.",
                e
            );
        }
    }

    @Override
    public List<Leitor> listarAtivos() {

        try {
            return leitorDao.queryForEq("ativo", true);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os leitores ativos.",
                e
            );
        }
    }

    private void validarEntidade(Leitor entidade) {

        if (entidade == null) {
            throw new IllegalArgumentException(
                "O leitor não pode ser nulo."
            );
        }
    }

    private void validarId(Integer id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID do leitor deve ser positivo."
            );
        }
    }
}

