
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import controller.BibliotecaController;
import controller.CatalogoController;
import controller.LeitorController;
import controller.CirculacaoController;

import model.ItemAcervo;
import model.Livro;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.leitor.LeitorService;
import service.emprestimo.EmprestimoService;
import service.reserva.ReservaService;

public class TesteIntegracao {

    private static int total;

    private static void conferir(boolean ok, String nome) {

        if (!ok) {
            throw new AssertionError(nome);
        }

        total++;
        System.out.println("OK: " + nome);
    }

    private static void rejeitar(Runnable acao, String nome) {

        boolean rejeitou = false;

        try {
            acao.run();

        } catch (IllegalArgumentException ex) {
            rejeitou = true;
        }

        conferir(rejeitou, nome);
    }

    public static void main(String[] args) throws Exception {

        Path diretorio = Paths.get("dados");
        Files.createDirectories(diretorio);

        Path arquivo = Files.createTempFile(
            diretorio,
            "teste-integracao-",
            ".db"
        );

        Files.deleteIfExists(arquivo);

        try (ConexaoBanco conexao =
                new ConexaoBanco(arquivo.toString())) {

            AcervoRepositoryORMLite acervoRepository =
                new AcervoRepositoryORMLite(
                    conexao.getConnectionSource()
                );

            LeitorRepositoryORMLite leitorRepository =
                new LeitorRepositoryORMLite(
                    conexao.getConnectionSource()
                );

            EmprestimoRepositoryORMLite emprestimoRepository =
                new EmprestimoRepositoryORMLite(
                    conexao.getConnectionSource()
                );

            ReservaRepositoryORMLite reservaRepository =
                new ReservaRepositoryORMLite(
                    conexao.getConnectionSource()
                );

            AcervoService acervoService = new AcervoService(
                acervoRepository,
                conexao.getGerenciadorTransacao()
            );

            LeitorService leitorService = new LeitorService(
                leitorRepository,
                conexao.getGerenciadorTransacao()
            );

            EmprestimoService emprestimoService =
                new EmprestimoService(
                    emprestimoRepository,
                    leitorRepository,
                    acervoRepository,
                    reservaRepository,
                    conexao.getGerenciadorTransacao()
                );

            ReservaService reservaService = new ReservaService(
                reservaRepository,
                leitorRepository,
                acervoRepository,
                emprestimoRepository,
                conexao.getGerenciadorTransacao()
            );

            CatalogoController catalogoController =
                new CatalogoController(acervoService);

            LeitorController leitorController =
                new LeitorController(leitorService);

            CirculacaoController circulacaoController =
                new CirculacaoController(
                    emprestimoService,
                    reservaService
                );

            BibliotecaController bibliotecaController =
                new BibliotecaController(
                    catalogoController,
                    leitorController,
                    circulacaoController
                );

            conferir(
                bibliotecaController.consultarAcervo().isEmpty(),
                "acervo começa vazio"
            );

            bibliotecaController.cadastrarLivro(
                1,
                "Dom Casmurro",
                "Machado de Assis",
                1899,
                "123",
                256
            );

            bibliotecaController.cadastrarMangaHQ(
                2,
                "One Piece",
                "Eiichiro Oda",
                1997,
                1,
                "Panini",
                "Mangá"
            );

            bibliotecaController.cadastrarMangaHQ(
                3,
                "Watchmen",
                "Alan Moore",
                1986,
                1,
                "DC",
                "HQ"
            );

            conferir(
                bibliotecaController.consultarAcervo().size() == 3,
                "cadastro das três categorias"
            );

            rejeitar(
                () -> bibliotecaController.cadastrarLivro(
                    1, "Outro", "Autor", 2020, "123", 50
                ),
                "páginas ou dados inválidos rejeitados"
            );

            rejeitar(
                () -> bibliotecaController.cadastrarLivro(
                    4, "Outro", "Autor", 2020, "456", -1
                ),
                "páginas negativas rejeitadas"
            );

            rejeitar(
                () -> bibliotecaController.cadastrarMangaHQ(
                    4, "Outro", "Autor", 2020,
                    1, "Editora", "Invalido"
                ),
                "categoria inválida rejeitada"
            );

            conferir(
                bibliotecaController.pesquisarMaterial(
                    "CASMURRO"
                ).size() == 1,
                "pesquisa por título sem distinção de caixa"
            );

            conferir(
                bibliotecaController.calcularPrazo(1) == 14
                && bibliotecaController.calcularPrazo(2) == 7
                && bibliotecaController.calcularPrazo(3) == 7,
                "prazos polimórficos"
            );

            conferir(
                bibliotecaController.atualizarMaterial(
                    new Livro(
                        1,
                        "Dom Casmurro - edição",
                        "Machado de Assis",
                        1899,
                        "123",
                        300
                    )
                ),
                "atualização por ID"
            );

            conferir(
                ((Livro) bibliotecaController.consultarAcervo()
                    .get(0)).getNumeroPaginas() == 300,
                "edição refletida no acervo"
            );

            conferir(
                bibliotecaController.removerMaterial(2),
                "inativação de material"
            );

            ItemAcervo materialInativado = null;

            for (ItemAcervo item :
                    bibliotecaController.consultarAcervo()) {

                if (item.getId() == 2) {
                    materialInativado = item;
                    break;
                }
            }

            conferir(
                materialInativado != null
                && !materialInativado.isAtivo(),
                "material inativado permanece no histórico"
            );

            conferir(
                !bibliotecaController.removerMaterial(99),
                "inativação de material inexistente"
            );

            rejeitar(
                () -> bibliotecaController.calcularPrazo(99),
                "prazo de ID inexistente rejeitado"
            );

            bibliotecaController.consultarAcervo().clear();

            conferir(
                bibliotecaController.consultarAcervo().size() == 3,
                "lista retornada não permite apagar o acervo"
            );

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(total + " testes aprovados.");
    }
}

