
package repository;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;

import exception.RepositorioException;
import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;
import persistence.LivroRegistro;
import persistence.MangaHQRegistro;
import persistence.MaterialMapper;
import persistence.MaterialRegistro;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação do repositório de acervo com SQLite e ORMLite.
 *
 * Os dados comuns são armazenados na tabela material.
 * Os dados específicos são armazenados nas tabelas livro
 * e manga_hq.
 *
 * O controle das transações é responsabilidade da camada
 * de serviços, utilizando o GerenciadorTransacao compartilhado.
 */
public class AcervoRepositoryORMLite implements AcervoRepository {

    private final Dao<MaterialRegistro, Integer> materialDao;
    private final Dao<LivroRegistro, Integer> livroDao;
    private final Dao<MangaHQRegistro, Integer> mangaHQDao;

    /**
     * Inicializa os DAOs utilizando a fonte compartilhada.
     */
    public AcervoRepositoryORMLite(
            ConnectionSource connectionSource
    ) {

        if (connectionSource == null) {
            throw new IllegalArgumentException(
                "A fonte de conexão é obrigatória."
            );
        }

        try {
            this.materialDao = DaoManager.createDao(
                connectionSource,
                MaterialRegistro.class
            );

            this.livroDao = DaoManager.createDao(
                connectionSource,
                LivroRegistro.class
            );

            this.mangaHQDao = DaoManager.createDao(
                connectionSource,
                MangaHQRegistro.class
            );

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível inicializar o repositório do acervo.",
                e
            );
        }
    }

    /**
     * Salva um material e seu registro específico.
     *
     * O ID é gerado pelo banco de dados.
     * A transação que engloba as duas inserções deve ser
     * controlada pelo AcervoService.
     */
    @Override
    public ItemAcervo salvar(ItemAcervo entidade) {

        validarEntidade(entidade);

        try {
            MaterialRegistro material =
                MaterialMapper.paraRegistro(entidade);

            materialDao.create(material);

            if (entidade instanceof Livro) {

                LivroRegistro livro =
                    MaterialMapper.paraRegistroLivro(
                        (Livro) entidade,
                        material
                    );

                livroDao.create(livro);

            } else if (entidade instanceof MangaHQs) {

                MangaHQRegistro manga =
                    MaterialMapper.paraRegistroMangaHQ(
                        (MangaHQs) entidade,
                        material
                    );

                mangaHQDao.create(manga);
            }

            return carregarDominio(material);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível salvar o material.",
                e
            );
        }
    }

    /**
     * Busca um material pelo identificador.
     */
    @Override
    public Optional<ItemAcervo> buscarPorId(Integer id) {

        validarId(id);

        try {
            MaterialRegistro material =
                materialDao.queryForId(id);

            if (material == null) {
                return Optional.empty();
            }

            return Optional.of(carregarDominio(material));

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível consultar o material.",
                e
            );
        }
    }

    /**
     * Lista todos os materiais, inclusive os inativos.
     */
    @Override
    public List<ItemAcervo> listarTodos() {

        try {
            return converterLista(materialDao.queryForAll());

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os materiais.",
                e
            );
        }
    }

    /**
     * Atualiza os dados comuns e específicos de um material.
     *
     * Não permite transformar Livro em MangaHQs ou vice-versa,
     * evitando inconsistências entre as tabelas relacionadas.
     */
    @Override
    public boolean atualizar(ItemAcervo entidade) {

        validarEntidade(entidade);
        validarId(entidade.getId());

        try {
            MaterialRegistro atual =
                materialDao.queryForId(entidade.getId());

            if (atual == null) {
                return false;
            }

            MaterialRegistro novo =
                MaterialMapper.paraRegistro(entidade);

            boolean tipoAtualEhLivro =
                MaterialRegistro.TIPO_LIVRO.equals(
                    atual.getTipoMaterial()
                );

            boolean novoTipoEhLivro =
                MaterialRegistro.TIPO_LIVRO.equals(
                    novo.getTipoMaterial()
                );

            if (tipoAtualEhLivro != novoTipoEhLivro) {
                throw new IllegalArgumentException(
                    "Não é permitido alterar o tipo de um material "
                    + "já cadastrado."
                );
            }

            if (tipoAtualEhLivro) {

                atualizarLivro(
                    entidade,
                    atual,
                    novo
                );

            } else {

                atualizarMangaHQ(
                    entidade,
                    atual,
                    novo
                );
            }

            return true;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível atualizar o material.",
                e
            );
        }
    }

    /**
     * Atualiza os dados de um livro existente.
     */
    private void atualizarLivro(
            ItemAcervo entidade,
            MaterialRegistro atual,
            MaterialRegistro novo
    ) throws SQLException {

        if (!(entidade instanceof Livro)) {
            throw new IllegalArgumentException(
                "O material cadastrado é um livro."
            );
        }

        LivroRegistro registro =
            livroDao.queryForId(atual.getId());

        if (registro == null) {
            throw new IllegalStateException(
                "Registro específico do livro não encontrado."
            );
        }

        atualizarDadosComuns(atual, novo);

        Livro livro = (Livro) entidade;

        registro.setIsbn(livro.getIsbn());
        registro.setNumeroPaginas(
            livro.getNumeroPaginas()
        );

        materialDao.update(atual);
        livroDao.update(registro);
    }

    /**
     * Atualiza os dados de um mangá ou HQ existente.
     */
    private void atualizarMangaHQ(
            ItemAcervo entidade,
            MaterialRegistro atual,
            MaterialRegistro novo
    ) throws SQLException {

        if (!(entidade instanceof MangaHQs)) {
            throw new IllegalArgumentException(
                "O material cadastrado é um mangá ou HQ."
            );
        }

        MangaHQRegistro registro =
            mangaHQDao.queryForId(atual.getId());

        if (registro == null) {
            throw new IllegalStateException(
                "Registro específico de mangá/HQ não encontrado."
            );
        }

        atualizarDadosComuns(atual, novo);

        MangaHQs manga = (MangaHQs) entidade;

        registro.setVolume(manga.getVolume());
        registro.setEditora(manga.getEditora());
        registro.setTipo(manga.getTipo());

        materialDao.update(atual);
        mangaHQDao.update(registro);
    }

    /**
     * A remoção é lógica para preservar o histórico.
     */
    @Override
    public boolean removerPorId(Integer id) {
        validarId(id);
        return inativar(id);
    }

    /**
     * Pesquisa materiais pelo título.
     */
    @Override
    public List<ItemAcervo> buscarPorTitulo(String termo) {

        if (termo == null || termo.trim().isEmpty()) {
            return new ArrayList<>();
        }

        try {
            List<MaterialRegistro> registros =
                materialDao.queryBuilder()
                    .where()
                    .like(
                        "titulo",
                        "%" + termo.trim() + "%"
                    )
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível pesquisar os materiais.",
                e
            );
        }
    }

    /**
     * Lista somente materiais ativos e disponíveis.
     */
    @Override
    public List<ItemAcervo> listarDisponiveis() {

        try {
            List<MaterialRegistro> registros =
                materialDao.queryBuilder()
                    .where()
                    .eq("ativo", true)
                    .and()
                    .eq("disponivel", true)
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os materiais disponíveis.",
                e
            );
        }
    }

    /**
     * Lista materiais ativos.
     */
    @Override
    public List<ItemAcervo> listarAtivos() {

        try {
            List<MaterialRegistro> registros =
                materialDao.queryForEq("ativo", true);

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível listar os materiais ativos.",
                e
            );
        }
    }

    /**
     * Inativa um material sem apagar seu registro.
     */
    @Override
    public boolean inativar(int materialId) {

        validarId(materialId);

        try {
            MaterialRegistro material =
                materialDao.queryForId(materialId);

            if (material == null || !material.isAtivo()) {
                return false;
            }

            material.setAtivo(false);
            material.setDisponivel(false);

            materialDao.update(material);

            return true;

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível inativar o material.",
                e
            );
        }
    }

    /**
     * Reconstrói o objeto de domínio conforme seu tipo.
     */
    private ItemAcervo carregarDominio(
            MaterialRegistro material
    ) throws SQLException {

        int id = material.getId();

        if (MaterialRegistro.TIPO_LIVRO.equals(
                material.getTipoMaterial())) {

            LivroRegistro livro =
                livroDao.queryForId(id);

            return MaterialMapper.paraDominio(
                material,
                livro,
                null
            );
        }

        if (MaterialRegistro.TIPO_MANGA_HQ.equals(
                material.getTipoMaterial())) {

            MangaHQRegistro manga =
                mangaHQDao.queryForId(id);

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
     * Converte uma lista de registros em objetos de domínio.
     */
    private List<ItemAcervo> converterLista(
            List<MaterialRegistro> registros
    ) throws SQLException {

        List<ItemAcervo> resultado = new ArrayList<>();

        for (MaterialRegistro registro : registros) {
            resultado.add(carregarDominio(registro));
        }

        return resultado;
    }

    /** Atualiza a disponibilidade na conexão da transação atual. */
    @Override
    public boolean atualizarDisponibilidade(int materialId, boolean disponivel) {
        validarId(materialId);
        try {
            MaterialRegistro registro = materialDao.queryForId(materialId);
            if (registro == null) return false;
            registro.setDisponivel(registro.isAtivo() && disponivel);
            return materialDao.update(registro) == 1;
        } catch (SQLException e) {
            throw new RepositorioException("Não foi possível atualizar a disponibilidade.", e);
        }
    }

    /**
     * Atualiza somente os dados editáveis do material.
     *
     * Os estados ativo e disponível são preservados conforme
     * estão no banco de dados, evitando reativação acidental
     * por referências antigas ou desatualizadas.
     */
    private void atualizarDadosComuns(
            MaterialRegistro destino,
            MaterialRegistro origem
    ) {

        destino.setTitulo(origem.getTitulo());
        destino.setAutor(origem.getAutor());
        destino.setAnoPublicacao(
            origem.getAnoPublicacao()
        );
        destino.setCaminhoCapa(origem.getCaminhoCapa());
    }

    /**
     * Valida a entidade e os tipos concretos aceitos.
     */
    private void validarEntidade(ItemAcervo entidade) {

        if (entidade == null) {
            throw new IllegalArgumentException(
                "O material não pode ser nulo."
            );
        }

        if (!(entidade instanceof Livro)
                && !(entidade instanceof MangaHQs)) {
            throw new IllegalArgumentException(
                "Tipo de material não suportado."
            );
        }
    }

    /**
     * Valida o identificador.
     */
    private void validarId(Integer id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }
    }
}
