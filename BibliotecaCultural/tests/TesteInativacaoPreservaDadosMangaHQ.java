
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import model.ItemAcervo;
import model.MangaHQs;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;

import service.acervo.AcervoService;

public class TesteInativacaoPreservaDadosMangaHQ {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-inativacao-manga-hq-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService acervo = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarPreservacao(acervo, banco);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE INATIVACAO DE MANGA/HQ PASSARAM!"
        );
    }

    private static void testarPreservacao(
            AcervoService acervo,
            ConexaoBanco banco
    ) throws Exception {

        MangaHQs manga = new MangaHQs(
            "One Piece - Volume de Teste",
            "Eiichiro Oda",
            1997,
            25,
            "Shueisha",
            "Mangá"
        );

        ItemAcervo cadastrado = acervo.cadastrar(manga);
        int id = cadastrado.getId();

        verificar(id > 0,
            "O mangá deveria ter sido cadastrado.");

        verificar(acervo.inativar(id),
            "A inativação deveria retornar true.");

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        Optional<ItemAcervo> resultado =
            acervo.buscarPorId(id);

        verificar(resultado.isPresent(),
            "O mangá deveria continuar cadastrado.");

        ItemAcervo preservado = resultado.get();

        verificar(preservado instanceof MangaHQs,
            "O material deveria continuar sendo MangaHQs.");

        MangaHQs mangaPreservado = (MangaHQs) preservado;

        verificar(!mangaPreservado.isAtivo(),
            "O mangá deveria estar inativo.");

        verificar(!mangaPreservado.isDisponivel(),
            "O mangá deveria estar indisponível.");

        verificar(
            "One Piece - Volume de Teste".equals(
                mangaPreservado.getTitulo()
            ),
            "O título deveria ser preservado."
        );

        verificar(
            "Eiichiro Oda".equals(
                mangaPreservado.getAutor()
            ),
            "O autor deveria ser preservado."
        );

        verificar(
            mangaPreservado.getAnoPublicacao() == 1997,
            "O ano de publicação deveria ser preservado."
        );

        verificar(
            mangaPreservado.getVolume() == 25,
            "O volume deveria ser preservado."
        );

        verificar(
            "Shueisha".equals(mangaPreservado.getEditora()),
            "A editora deveria ser preservada."
        );

        verificar(
            "Mangá".equals(mangaPreservado.getTipo()),
            "O tipo deveria ser preservado."
        );

        List<ItemAcervo> todos = acervo.listarTodos();

        verificar(
            todos.size() == 1,
            "O material inativo deveria continuar na listagem geral."
        );

        verificar(
            acervo.listarAtivos().isEmpty(),
            "Não deveria existir material ativo."
        );

        verificar(
            acervo.listarDisponiveis().isEmpty(),
            "Não deveria existir material disponível."
        );

        verificarRegistroEspecifico(banco, id);

        System.out.println(
            "OK: material inativado sem exclusão."
        );

        System.out.println(
            "OK: título, autor e ano preservados."
        );

        System.out.println(
            "OK: volume, editora e tipo preservados."
        );

        System.out.println(
            "OK: listagens respeitam o estado inativo."
        );

        System.out.println(
            "OK: registro específico preservado no banco."
        );
    }

    private static void verificarRegistroEspecifico(
            ConexaoBanco banco,
            int id
    ) throws Exception {

        String sql =
            "SELECT volume, editora, tipo "
            + "FROM manga_hq WHERE material_id = " + id;

        try (java.sql.Statement st =
                banco.getConexaoJdbc().createStatement();
             java.sql.ResultSet rs = st.executeQuery(sql)) {

            verificar(rs.next(),
                "O registro específico deveria continuar no banco.");

            verificar(rs.getInt("volume") == 25,
                "O volume no banco deveria ser 25.");

            verificar(
                "Shueisha".equals(rs.getString("editora")),
                "A editora no banco deveria ser preservada."
            );

            verificar(
                "Mangá".equals(rs.getString("tipo")),
                "O tipo no banco deveria ser preservado."
            );
        }
    }

    private static void verificar(
            boolean condicao,
            String mensagem
    ) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
