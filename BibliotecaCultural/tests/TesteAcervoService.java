
package tests;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Testa a integração do AcervoService com SQLite e ORMLite.
 */
public class TesteAcervoService {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-acervo-teste-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService service = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarCadastro(service);
                testarConsultas(service);
                testarAtualizacao(service);
                testarInativacao(service);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DO ACERVO FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarCadastro(
            AcervoService service
    ) {

        Livro livro = new Livro(
            "Clean Code",
            "Robert C. Martin",
            2008,
            "9780132350884",
            464
        );

        ItemAcervo livroSalvo = service.cadastrar(livro);

        verificar(
            livroSalvo.getId() > 0,
            "O ID do livro deve ser gerado pelo banco."
        );

        MangaHQs manga = new MangaHQs(
            "One Piece",
            "Eiichiro Oda",
            1997,
            1,
            "Shueisha",
            "Mangá"
        );

        ItemAcervo mangaSalvo = service.cadastrar(manga);

        verificar(
            mangaSalvo.getId() > 0,
            "O ID do mangá deve ser gerado pelo banco."
        );

        verificar(
            livroSalvo.getId() != mangaSalvo.getId(),
            "Os materiais devem possuir IDs diferentes."
        );

        System.out.println(
            "OK: cadastro de livro e mangá."
        );
    }

    private static void testarConsultas(
            AcervoService service
    ) {

        List<ItemAcervo> todos = service.listarTodos();

        verificar(
            todos.size() == 2,
            "Deveriam existir dois materiais cadastrados."
        );

        List<ItemAcervo> ativos = service.listarAtivos();

        verificar(
            ativos.size() == 2,
            "Deveriam existir dois materiais ativos."
        );

        List<ItemAcervo> disponiveis =
            service.listarDisponiveis();

        verificar(
            disponiveis.size() == 2,
            "Deveriam existir dois materiais disponíveis."
        );

        List<ItemAcervo> pesquisa =
            service.buscarPorTitulo("Clean");

        verificar(
            pesquisa.size() == 1,
            "A pesquisa pelo título deveria retornar um livro."
        );

        ItemAcervo livroEncontrado =
            service.buscarPorId(pesquisa.get(0).getId())
                .orElseThrow(() ->
                    new AssertionError("Livro não encontrado.")
                );

        verificar(
            livroEncontrado instanceof Livro,
            "O material recuperado deveria ser um Livro."
        );

        Livro livro = (Livro) livroEncontrado;

        verificar(
            "9780132350884".equals(livro.getIsbn()),
            "O ISBN não foi preservado."
        );

        verificar(
            livro.getNumeroPaginas() == 464,
            "O número de páginas não foi preservado."
        );

        Optional<ItemAcervo> resultadoManga =
            service.buscarPorId(2);

        verificar(
            resultadoManga.isPresent(),
            "O mangá deveria ser encontrado."
        );

        verificar(
            resultadoManga.get() instanceof MangaHQs,
            "O material recuperado deveria ser um MangaHQs."
        );

        MangaHQs manga = (MangaHQs) resultadoManga.get();

        verificar(
            manga.getVolume() == 1,
            "O volume do mangá não foi preservado."
        );

        verificar(
            "Shueisha".equals(manga.getEditora()),
            "A editora do mangá não foi preservada."
        );

        verificar(
            "Mangá".equals(manga.getTipo()),
            "O tipo do mangá não foi preservado."
        );

        System.out.println(
            "OK: consultas e recuperação dos dados específicos."
        );
    }

    private static void testarAtualizacao(
            AcervoService service
    ) {

        ItemAcervo encontrado = service.buscarPorTitulo(
            "Clean Code"
        ).get(0);

        Livro livro = (Livro) encontrado;

        livro.setTitulo("Clean Code - Edição revisada");
        livro.setNumeroPaginas(500);

        boolean atualizado = service.atualizar(livro);

        verificar(
            atualizado,
            "A atualização deveria ser concluída."
        );

        ItemAcervo atualizadoNoBanco =
            service.buscarPorId(livro.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "Livro atualizado não foi encontrado."
                    )
                );

        verificar(
            "Clean Code - Edição revisada".equals(
                atualizadoNoBanco.getTitulo()
            ),
            "O novo título não foi persistido."
        );

        verificar(
            ((Livro) atualizadoNoBanco).getNumeroPaginas() == 500,
            "O novo número de páginas não foi persistido."
        );

        System.out.println(
            "OK: atualização dos dados do material."
        );
    }

    private static void testarInativacao(
            AcervoService service
    ) {

        ItemAcervo livro = service.buscarPorTitulo(
            "Clean Code - Edição revisada"
        ).get(0);

        boolean inativado = service.inativar(livro.getId());

        verificar(
            inativado,
            "O material deveria ser inativado."
        );

        ItemAcervo materialPreservado =
            service.buscarPorId(livro.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "O material inativado não deveria ser apagado."
                    )
                );

        verificar(
            !materialPreservado.isAtivo(),
            "O material deveria estar inativo."
        );

        verificar(
            !materialPreservado.isDisponivel(),
            "O material inativado não deveria estar disponível."
        );

        verificar(
            service.listarTodos().size() == 2,
            "O histórico dos dois materiais deveria ser preservado."
        );

        verificar(
            service.listarAtivos().size() == 1,
            "Deveria existir somente um material ativo."
        );

        verificar(
            service.listarDisponiveis().size() == 1,
            "Deveria existir somente um material disponível."
        );

        System.out.println(
            "OK: inativação lógica e preservação do histórico."
        );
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
