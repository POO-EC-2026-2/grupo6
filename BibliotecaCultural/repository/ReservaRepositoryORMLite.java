package repository;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.support.ConnectionSource;
import exception.RepositorioException;
import model.ItemAcervo;
import model.Leitor;
import model.Reserva;
import model.StatusReserva;
import persistence.LivroRegistro;
import persistence.MangaHQRegistro;
import persistence.MaterialMapper;
import persistence.MaterialRegistro;
import persistence.ReservaRegistro;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação do repositório de reservas com SQLite e ORMLite.
 *
 * Preserva o histórico e organiza a fila por data de solicitação
 * e identificador, respeitando a ordem FIFO.
 *
 * O controle das transações é responsabilidade dos serviços.
 */
public class ReservaRepositoryORMLite implements ReservaRepository {

    private final Dao<ReservaRegistro, Integer> reservaDao;
    private final Dao<Leitor, Integer> leitorDao;
    private final Dao<MaterialRegistro, Integer> materialDao;
    private final Dao<LivroRegistro, Integer> livroDao;
    private final Dao<MangaHQRegistro, Integer> mangaHQDao;

    public ReservaRepositoryORMLite(
            ConnectionSource connectionSource
    ) {

        if (connectionSource == null) {
            throw new IllegalArgumentException(
                "A fonte de conexão é obrigatória."
            );
        }

        try {
            reservaDao = DaoManager.createDao(
                connectionSource,
                ReservaRegistro.class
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
                "Não foi possível inicializar o repositório de reservas.",
                e
            );
        }
    }

    /**
     * Salva uma nova reserva.
     * O identificador é gerado pelo banco de dados.
     */
    @Override
    public Reserva salvar(Reserva entidade) {

        validarEntidade(entidade);

        try {
            Leitor leitor = carregarLeitor(
                entidade.getLeitor().getId()
            );

            MaterialRegistro material =
                carregarMaterialRegistro(
                    entidade.getMaterial().getId()
                );

            ReservaRegistro registro = new ReservaRegistro(
                leitor,
                material,
                entidade.getDataSolicitacao(),
                entidade.getStatus()
            );

            reservaDao.create(registro);

            return carregarDominio(registro);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível cadastrar a reserva.",
                e
            );
        }
    }

    /**
     * Busca uma reserva pelo identificador.
     */
    @Override
    public Optional<Reserva> buscarPorId(Integer id) {

        validarId(id);

        try {
            ReservaRegistro registro = reservaDao.queryForId(id);

            if (registro == null) {
                return Optional.empty();
            }

            return Optional.of(carregarDominio(registro));

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível consultar a reserva.",
                e
            );
        }
    }

    /**
     * Lista todas as reservas, inclusive as finalizadas.
     */
    @Override
    public List<Reserva> listarTodos() {

        try {
            return converterLista(reservaDao.queryForAll());

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar as reservas.",
                e
            );
        }
    }

    /**
     * Atualiza os dados de uma reserva existente.
     */
    @Override
    public boolean atualizar(Reserva entidade) {

        validarEntidade(entidade);
        validarId(entidade.getId());

        try {
            ReservaRegistro registro =
                reservaDao.queryForId(entidade.getId());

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
            registro.setDataSolicitacao(
                entidade.getDataSolicitacao()
            );
            registro.setStatus(entidade.getStatus());

            reservaDao.update(registro);

            return true;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível atualizar a reserva.",
                e
            );
        }
    }

    /**
     * Cancela logicamente uma reserva.
     * O registro permanece no histórico.
     */
    @Override
    public boolean removerPorId(Integer id) {

        validarId(id);

        try {
            ReservaRegistro registro = reservaDao.queryForId(id);

            if (registro == null) {
                return false;
            }

            if (!reservaAtiva(registro.getStatus())) {
                return false;
            }

            registro.setStatus(StatusReserva.CANCELADA);

            reservaDao.update(registro);

            return true;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível cancelar a reserva.",
                e
            );
        }
    }

    /**
     * Lista todas as reservas de um leitor.
     */
    @Override
    public List<Reserva> listarPorLeitor(int leitorId) {

        validarId(leitorId);

        try {
            List<ReservaRegistro> registros =
                reservaDao.queryBuilder()
                    .where()
                    .eq("leitor_id", leitorId)
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar as reservas do leitor.",
                e
            );
        }
    }

    /**
     * Lista todas as reservas de um material.
     */
    @Override
    public List<Reserva> listarPorMaterial(int materialId) {

        validarId(materialId);

        try {
            List<ReservaRegistro> registros =
                reservaDao.queryBuilder()
                    .where()
                    .eq("material_id", materialId)
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar as reservas do material.",
                e
            );
        }
    }

    /**
     * Lista a fila de reservas aguardando atendimento.
     *
     * A ordenação FIFO utiliza:
     * 1. Data de solicitação crescente.
     * 2. ID crescente em caso de empate.
     */
    @Override
    public List<Reserva> listarFilaPorMaterial(int materialId) {

        validarId(materialId);

        try {
            QueryBuilder<ReservaRegistro, Integer> query =
                reservaDao.queryBuilder();

            query.orderBy("data_solicitacao", true);
            query.orderBy("id", true);

            List<ReservaRegistro> registros =
                query.where()
                    .eq("material_id", materialId)
                    .and()
                    .eq("status", StatusReserva.AGUARDANDO)
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível consultar a fila de reservas.",
                e
            );
        }
    }

    /**
     * Busca a próxima reserva válida de um material.
     *
     * Considera reservas aguardando ou já disponibilizadas
     * para o leitor da vez.
     */
    @Override
    public Optional<Reserva> buscarProximaReserva(int materialId) {

        validarId(materialId);

        try {
            QueryBuilder<ReservaRegistro, Integer> query =
                reservaDao.queryBuilder();

            query.orderBy("data_solicitacao", true);
            query.orderBy("id", true);

            List<ReservaRegistro> registros =
                query.where()
                    .eq("material_id", materialId)
                    .and()
                    .in(
                        "status",
                        StatusReserva.AGUARDANDO,
                        StatusReserva.DISPONIVEL
                    )
                    .query();

            if (registros.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(
                carregarDominio(registros.get(0))
            );

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível buscar a próxima reserva.",
                e
            );
        }
    }

    /**
     * Verifica se existe reserva ativa para um material.
     */
    @Override
    public boolean existeReservaAtiva(int materialId) {

        validarId(materialId);

        try {
            QueryBuilder<ReservaRegistro, Integer> query =
                reservaDao.queryBuilder();

            query.where()
                .eq("material_id", materialId)
                .and()
                .in(
                    "status",
                    StatusReserva.AGUARDANDO,
                    StatusReserva.DISPONIVEL
                );

            query.setCountOf(true);
            return reservaDao.countOf(query.prepare()) > 0;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível verificar reservas ativas.",
                e
            );
        }
    }

    /**
     * Verifica se um leitor já possui reserva ativa
     * para determinado material.
     */
    @Override
    public boolean existeReservaPorLeitor(
            int leitorId,
            int materialId
    ) {

        validarId(leitorId);
        validarId(materialId);

        try {
            QueryBuilder<ReservaRegistro, Integer> query =
                reservaDao.queryBuilder();

            query.where()
                .eq("leitor_id", leitorId)
                .and()
                .eq("material_id", materialId)
                .and()
                .in(
                    "status",
                    StatusReserva.AGUARDANDO,
                    StatusReserva.DISPONIVEL
                );

            query.setCountOf(true);
            return reservaDao.countOf(query.prepare()) > 0;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível verificar a reserva do leitor.",
                e
            );
        }
    }

    /**
     * Reconstrói uma reserva com suas associações completas.
     */
    private Reserva carregarDominio(
            ReservaRegistro registro
    ) throws SQLException {

        if (registro == null) {
            throw new IllegalArgumentException(
                "Registro de reserva não pode ser nulo."
            );
        }

        Leitor leitor = registro.getLeitor();

        if (leitor == null) {
            throw new IllegalStateException(
                "Leitor associado à reserva não encontrado."
            );
        }

        leitorDao.refresh(leitor);

        MaterialRegistro material = registro.getMaterial();

        if (material == null) {
            throw new IllegalStateException(
                "Material associado à reserva não encontrado."
            );
        }

        materialDao.refresh(material);

        ItemAcervo item = carregarMaterial(material);

        return new Reserva(
            registro.getId(),
            leitor,
            item,
            registro.getDataSolicitacao(),
            registro.getStatus()
        );
    }

    /**
     * Reconstrói o material associado à reserva.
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
     * Converte vários registros em objetos de domínio.
     */
    private List<Reserva> converterLista(
            List<ReservaRegistro> registros
    ) throws SQLException {

        List<Reserva> resultado = new ArrayList<>();

        for (ReservaRegistro registro : registros) {
            resultado.add(carregarDominio(registro));
        }

        return resultado;
    }

    /**
     * Verifica se o status representa uma reserva ativa.
     */
    private boolean reservaAtiva(StatusReserva status) {
        return status == StatusReserva.AGUARDANDO
            || status == StatusReserva.DISPONIVEL;
    }

    private void validarEntidade(Reserva entidade) {
        if (entidade == null) {
            throw new IllegalArgumentException(
                "A reserva não pode ser nula."
            );
        }
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID deve ser positivo."
            );
        }
    }
}
