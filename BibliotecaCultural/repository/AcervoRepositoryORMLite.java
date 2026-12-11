
package repository;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.misc.TransactionManager;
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
import java.util.concurrent.Callable;

/**
 * Implementação do repositório de acervo utilizando ORMLite.
 *
 * Persiste os dados comuns na tabela material e os dados
 * específicos nas tabelas livro e manga_hq.
 */
public class AcervoRepositoryORMLite implements AcervoRepository {

    private final Dao<MaterialRegistro, Integer> materialDao;
    private final Dao<LivroRegistro, Integer> livroDao;
    private final Dao<MangaHQRegistro, Integer> mangaHQDao;
    private final ConnectionSource connectionSource;

    public AcervoRepositoryORMLite(ConnectionSource connectionSource) {

        if (connectionSource == null) {
            throw new IllegalArgumentException(
                "A fonte de conexão é obrigatória."
            );
        }

        try {
            this.connectionSource = connectionSource;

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

    @Override
    public ItemAcervo salvar(ItemAcervo entidade) {

        if (entidade == null) {
            throw new IllegalArgumentException(
                "O material não pode ser nulo."
            );
        }

        try {
            return executarTransacao(() -> {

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

                } else {
                    throw new IllegalArgumentException(
                        "Tipo de material não suportado."
                    );
                }

                return carregarDominio(material);
            });

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível salvar o material.",
                e
            );
        }
    }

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

    @Override
    public boolean atualizar(ItemAcervo entidade) {

        if (entidade == null) {
            throw new IllegalArgumentException(
                "O material não pode ser nulo."
            );
        }

        validarId(entidade.getId());

        try {
            return executarTransacao(() -> {

                MaterialRegistro atual =
                    materialDao.queryForId(entidade.getId());

                if (atual == null) {
                    return false;
                }

                MaterialRegistro novo =
                    MaterialMapper.paraRegistro(entidade);

                boolean eraLivro =
                    MaterialRegistro.TIPO_LIVRO.equals(
                        atual.getTipoMaterial()
                    );

                boolean seraLivro =
                    MaterialRegistro.TIPO_LIVRO.equals(
                        novo.getTipoMaterial()
                    );

                atualizarDadosComuns(atual, novo);

                materialDao.update(atual);

                if (eraLivro && seraLivro) {

                    LivroRegistro registro =
                        obterLivro(atual);

                    LivroRegistro atualizado =
                        MaterialMapper.paraRegistroLivro(
                            (Livro) entidade,
                            atual
                        );

                    if (registro == null) {
                        livroDao.create(atualizado);
                    } else {
                        registro.setIsbn(atualizado.getIsbn());
                        registro.setNumeroPaginas(
                            atualizado.getNumeroPaginas()
                        );

                        livroDao.update(registro);
                    }

                } else if (!eraLivro && !seraLivro) {

                    MangaHQRegistro registro =
                        obterMangaHQ(atual);

                    MangaHQRegistro atualizado =
                        MaterialMapper.paraRegistroMangaHQ(
                            (MangaHQs) entidade,
                            atual
                        );

                    if (registro == null) {
                        mangaHQDao.create(atualizado);
                    } else {
                        registro.setVolume(atualizado.getVolume());
                        registro.setEditora(atualizado.getEditora());
                        registro.setTipo(atualizado.getTipo());

                        mangaHQDao.update(registro);
                    }

                } else if (eraLivro) {

                    LivroRegistro registro = obterLivro(atual);

                    if (registro != null) {
                        livroDao.delete(registro);
                    }

                    mangaHQDao.create(
                        MaterialMapper.paraRegistroMangaHQ(
                            (MangaHQs) entidade,
                            atual
                        )
                    );

                } else {

                    MangaHQRegistro registro = obterMangaHQ(atual);

                    if (registro != null) {
                        mangaHQDao.delete(registro);
                    }

                    livroDao.create(
                        MaterialMapper.paraRegistroLivro(
                            (Livro) entidade,
                            atual
                        )
                    );
                }

                return true;
            });

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível atualizar o material.",
                e
            );
        }
    }

    /**
     * A remoção preserva o registro e seu histórico.
     * Por isso, removerPorId realiza uma inativação lógica.
     */
    @Override
    public boolean removerPorId(Integer id) {
        validarId(id);
        return inativar(id);
    }

    @Override
    public List<ItemAcervo> buscarPorTitulo(String termo) {

        if (termo == null || termo.trim().isEmpty()) {
            return new ArrayList<>();
        }

        try {
            List<MaterialRegistro> registros =
                materialDao.queryBuilder()
                    .where()
                    .like("titulo", "%" + termo.trim() + "%")
                    .query();

            return converterLista(registros);

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível pesquisar os materiais.",
                e
            );
        }
    }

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

    @Override
    public boolean inativar(int materialId) {

        validarId(materialId);

        try {
            return executarTransacao(() -> {

                MaterialRegistro material =
                    materialDao.queryForId(materialId);

                if (material == null || !material.isAtivo()) {
                    return false;
                }

                material.setAtivo(false);
                materialDao.update(material);

                return true;
            });

        } catch (SQLException e) {
            throw new RepositorioException(
                "Não foi possível inativar o material.",
                e
            );
        }
    }

    private ItemAcervo carregarDominio(
            MaterialRegistro material
    ) throws SQLException {

        LivroRegistro livro = obterLivro(material);
        MangaHQRegistro manga = obterMangaHQ(material);

        return MaterialMapper.paraDominio(
            material,
            livro,
            manga
        );
    }

    private LivroRegistro obterLivro(
            MaterialRegistro material
    ) throws SQLException {

        List<LivroRegistro> registros =
            livroDao.queryForEq("material", material);

        return registros.isEmpty() ? null : registros.get(0);
    }

    private MangaHQRegistro obterMangaHQ(
            MaterialRegistro material
    ) throws SQLException {

        List<MangaHQRegistro> registros =
            mangaHQDao.queryForEq("material", material);

        return registros.isEmpty() ? null : registros.get(0);
    }

    private List<ItemAcervo> converterLista(
            List<MaterialRegistro> registros
    ) throws SQLException {

        List<ItemAcervo> resultado = new ArrayList<>();

        for (MaterialRegistro registro : registros) {
            resultado.add(carregarDominio(registro));
        }

        return resultado;
    }

    private void atualizarDadosComuns(
            MaterialRegistro destino,
            MaterialRegistro origem
    ) {

        destino.setTitulo(origem.getTitulo());
        destino.setAutor(origem.getAutor());
        destino.setAnoPublicacao(origem.getAnoPublicacao());
        destino.setTipoMaterial(origem.getTipoMaterial());
        destino.setDisponivel(origem.isDisponivel());
        destino.setAtivo(origem.isAtivo());
        destino.setCaminhoCapa(origem.getCaminhoCapa());
    }

    private void validarId(Integer id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }
    }

    private <T> T executarTransacao(
            Callable<T> operacao
    ) throws SQLException {

        return TransactionManager.callInTransaction(
            connectionSource,
            operacao
        );
    }
}
