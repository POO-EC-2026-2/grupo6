package repository;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.support.ConnectionSource;
import exception.RepositorioException;
import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.StatusEmprestimo;
import persistence.EmprestimoRegistro;
import persistence.LivroRegistro;
import persistence.MangaHQRegistro;
import persistence.MaterialMapper;
import persistence.MaterialRegistro;
import model.Livro;
import model.MangaHQs;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação do repositório de empréstimos com SQLite e ORMLite.
 *
 * As associações com leitor e material são reconstruídas
 * a partir dos respectivos registros persistidos.
 *
 * O controle das transações é responsabilidade dos serviços.
 */
public class EmprestimoRepositoryORMLite
        implements EmprestimoRepository {

    private final Dao<EmprestimoRegistro, Integer> emprestimoDao;
    private final Dao<Leitor, Integer> leitorDao;
    private final Dao<MaterialRegistro, Integer> materialDao;
    private final Dao<LivroRegistro, Integer> livroDao;
    private final Dao<MangaHQRegistro, Integer> mangaHQDao;

    public EmprestimoRepositoryORMLite(
            ConnectionSource connectionSource
    ) {

        if (connectionSource == null) {
            throw new IllegalArgumentException(
                "A fonte de conexão é obrigatória."
            );
        }

        try {
            emprestimoDao = DaoManager.createDao(
                connectionSource,
                EmprestimoRegistro.class
            );

            leitorDao = DaoManager.createDao(
                connectionSource,
                Leitor.class
            );

            materialDao = DaoManager.createDao(
                connectionSource,
                MaterialRegistro.class
            );

            livroDao = DaoManager.createDao(
                connectionSource,
                LivroRegistro.class
            );

            mangaHQDao = DaoManager.createDao(
                connectionSource,
                MangaHQRegistro.class
            );

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível inicializar o repositório de empréstimos.",
                e
            );
        }
    }

    /**
     * Salva um novo empréstimo.
     * O identificador é gerado pelo banco de dados.
     */
    @Override
    public Emprestimo salvar(Emprestimo entidade) {

        validarEntidade(entidade);

        try {
            Leitor leitor = carregarLeitor(
                entidade.getLeitor().getId()
            );

            MaterialRegistro material = carregarMaterialRegistro(
                entidade.getMaterial().getId()
            );

            EmprestimoRegistro registro =
                new EmprestimoRegistro(
                    leitor,
                    material,
                    entidade.getDataEmprestimo(),
                    entidade.getDataPrevistaDevolucao(),
                    entidade.getDataDevolucao(),
                    entidade.getStatus(),
                    entidade.getQuantidadeRenovacoes()
                );

            emprestimoDao.create(registro);

            return carregarDominio(registro);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível cadastrar o empréstimo.",
                e
            );
        }
    }

    /**
     * Busca um empréstimo pelo identificador.
     */
    @Override
    public Optional<Emprestimo> buscarPorId(Integer id) {

        validarId(id);

        try {
            EmprestimoRegistro registro =
                emprestimoDao.queryForId(id);

            if (registro == null) {
                return Optional.empty();
            }

            return Optional.of(carregarDominio(registro));

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível consultar o empréstimo.",
                e
            );
        }
    }

    /**
     * Lista todos os empréstimos, inclusive os devolvidos.
     */
    @Override
    public List<Emprestimo> listarTodos() {

        try {
            List<EmprestimoRegistro> registros =
                emprestimoDao.queryForAll();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os empréstimos.",
                e
            );
        }
    }

    /**
     * Atualiza os dados de um empréstimo existente.
     */
    @Override
    public boolean atualizar(Emprestimo entidade) {

        validarEntidade(entidade);
        validarId(entidade.getId());

        try {
            EmprestimoRegistro registro =
                emprestimoDao.queryForId(entidade.getId());

            if (registro == null) {
                return false;
            }

            Leitor leitor = carregarLeitor(
                entidade.getLeitor().getId()
            );

            MaterialRegistro material =
                carregarMaterialRegistro(
                    entidade.getMaterial().getId()
                );

            registro.setLeitor(leitor);
            registro.setMaterial(material);
            registro.setDataEmprestimo(
                entidade.getDataEmprestimo()
            );
            registro.setDataPrevistaDevolucao(
                entidade.getDataPrevistaDevolucao()
            );
            registro.setDataDevolucao(
                entidade.getDataDevolucao()
            );
            registro.setStatus(entidade.getStatus());
            registro.setQuantidadeRenovacoes(
                entidade.getQuantidadeRenovacoes()
            );

            emprestimoDao.update(registro);

            return true;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível atualizar o empréstimo.",
                e
            );
        }
    }

    /**
     * Empréstimos são registros históricos.
     * Não é permitido apagá-los fisicamente.
     */
    @Override
    public boolean removerPorId(Integer id) {

        validarId(id);

        throw new UnsupportedOperationException(
            "Empréstimos fazem parte do histórico de circulação "
            + "e não podem ser excluídos fisicamente."
        );
    }

    /**
     * Lista empréstimos de determinado leitor.
     */
    @Override
    public List<Emprestimo> listarPorLeitor(int leitorId) {

        validarId(leitorId);

        try {
            List<EmprestimoRegistro> registros =
                emprestimoDao.queryBuilder()
                    .where()
                    .eq("leitor_id", leitorId)
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os empréstimos do leitor.",
                e
            );
        }
    }

    /**
     * Lista empréstimos ainda ativos.
     */
    @Override
    public List<Emprestimo> listarAtivos() {

        try {
            List<EmprestimoRegistro> registros =
                emprestimoDao.queryForEq(
                    "status",
                    StatusEmprestimo.ATIVO
                );

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os empréstimos ativos.",
                e
            );
        }
    }

    /**
     * Lista empréstimos ativos cuja data prevista
     * de devolução é anterior à data de referência.
     *
     * O formato ISO yyyy-MM-dd permite comparação textual
     * cronológica no SQLite.
     */
    @Override
    public List<Emprestimo> listarAtrasados(
            LocalDate dataReferencia
    ) {

        if (dataReferencia == null) {
            throw new IllegalArgumentException(
                "A data de referência é obrigatória."
            );
        }

        try {
            List<EmprestimoRegistro> registros =
                emprestimoDao.queryBuilder()
                    .where()
                    .eq("status", StatusEmprestimo.ATIVO)
                    .and()
                    .lt(
                        "data_prevista_devolucao",
                        dataReferencia
                    )
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os empréstimos atrasados.",
                e
            );
        }
    }

    /**
     * Lista empréstimos associados a determinado material.
     */
    @Override
    public List<Emprestimo> listarPorMaterial(int materialId) {

        validarId(materialId);

        try {
            List<EmprestimoRegistro> registros =
                emprestimoDao.queryBuilder()
                    .where()
                    .eq("material_id", materialId)
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os empréstimos do material.",
                e
            );
        }
    }

    /**
     * Conta empréstimos ativos de determinado leitor.
     */
    @Override
    public int contarAtivosPorLeitor(int leitorId) {

        validarId(leitorId);

        try {
            QueryBuilder<EmprestimoRegistro, Integer> query =
                emprestimoDao.queryBuilder();

            query.where()
                .eq("leitor_id", leitorId)
                .and()
                .eq("status", StatusEmprestimo.ATIVO);

            query.setCountOf(true);
            return (int) emprestimoDao.countOf(query.prepare());

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível contar os empréstimos ativos do leitor.",
                e
            );
        }
    }

    /**
     * Verifica se existe empréstimo ativo para um material.
     */
    @Override
    public boolean existeEmprestimoAtivo(int materialId) {

        validarId(materialId);

        try {
            QueryBuilder<EmprestimoRegistro, Integer> query =
                emprestimoDao.queryBuilder();

            query.where()
                .eq("material_id", materialId)
                .and()
                .eq("status", StatusEmprestimo.ATIVO);
            
            query.setCountOf(true);
            return emprestimoDao.countOf(query.prepare()) > 0;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível verificar empréstimos ativos do material.",
                e
            );
        }
    }

    /**
     * Reconstrói um empréstimo com suas associações completas.
     */
    private Emprestimo carregarDominio(
            EmprestimoRegistro registro
    ) throws SQLException {

        if (registro == null) {
            throw new IllegalArgumentException(
                "Registro de empréstimo não pode ser nulo."
            );
        }

        Leitor leitorRegistro = registro.getLeitor();

        if (leitorRegistro == null) {
            throw new IllegalStateException(
                "Leitor associado ao empréstimo não encontrado."
            );
        }

        leitorDao.refresh(leitorRegistro);

        MaterialRegistro materialRegistro =
            registro.getMaterial();

        if (materialRegistro == null) {
            throw new IllegalStateException(
                "Material associado ao empréstimo não encontrado."
            );
        }

        materialDao.refresh(materialRegistro);

        ItemAcervo material = carregarMaterial(materialRegistro);

        return new Emprestimo(
            registro.getId(),
            leitorRegistro,
            material,
            registro.getDataEmprestimo(),
            registro.getDataPrevistaDevolucao(),
            registro.getDataDevolucao(),
            registro.getStatus(),
            registro.getQuantidadeRenovacoes()
        );
    }

    /**
     * Reconstrói o material associado ao empréstimo.
     */
    private ItemAcervo carregarMaterial(
            MaterialRegistro material
    ) throws SQLException {

        int id = material.getId();

        if (MaterialRegistro.TIPO_LIVRO.equals(
                material.getTipoMaterial())) {

            LivroRegistro livro = livroDao.queryForId(id);

            return MaterialMapper.paraDominio(
                material,
                livro,
                null
            );
        }

        if (MaterialRegistro.TIPO_MANGA_HQ.equals(
                material.getTipoMaterial())) {

            MangaHQRegistro manga = mangaHQDao.queryForId(id);

            return MaterialMapper.paraDominio(
                material,
                null,
                manga
            );
        }

        throw new IllegalStateException(
            "Tipo de material desconhecido para o ID " + id
        );
    }

    /**
     * Busca o leitor persistido.
     */
    private Leitor carregarLeitor(int leitorId)
            throws SQLException {

        validarId(leitorId);

        Leitor leitor = leitorDao.queryForId(leitorId);

        if (leitor == null) {
            throw new IllegalArgumentException(
                "Leitor não encontrado: " + leitorId
            );
        }

        return leitor;
    }

    /**
     * Busca o registro principal do material.
     */
    private MaterialRegistro carregarMaterialRegistro(
            int materialId
    ) throws SQLException {

        validarId(materialId);

        MaterialRegistro material =
            materialDao.queryForId(materialId);

        if (material == null) {
            throw new IllegalArgumentException(
                "Material não encontrado: " + materialId
            );
        }

        return material;
    }

    /**
     * Converte uma lista de registros persistidos.
     */
    private List<Emprestimo> converterLista(
            List<EmprestimoRegistro> registros
    ) throws SQLException {

        List<Emprestimo> resultado = new ArrayList<>();

        for (EmprestimoRegistro registro : registros) {
            resultado.add(carregarDominio(registro));
        }

        return resultado;
    }

    /**
     * Valida a entidade recebida.
     */
    private void validarEntidade(Emprestimo entidade) {

        if (entidade == null) {
            throw new IllegalArgumentException(
                "O empréstimo não pode ser nulo."
            );
        }
    }

    /**
     * Valida identificadores.
     */
    private void validarId(Integer id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID deve ser positivo."
            );
        }
    }
}
