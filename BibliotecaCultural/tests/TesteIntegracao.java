package tests;

import controller.*;
import model.*;
import persistence.ConexaoBanco;
import repository.*;

import service.acervo.AcervoService;
import service.leitor.LeitorService;
import service.emprestimo.EmprestimoService;
import service.reserva.ReservaService;

import java.nio.file.Files;
import java.nio.file.Path;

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

    private static BibliotecaController criarController(
            ConexaoBanco banco) {

        AcervoRepositoryORMLite acervo =
            new AcervoRepositoryORMLite(
                banco.getConnectionSource());

        LeitorRepositoryORMLite leitores =
            new LeitorRepositoryORMLite(
                banco.getConnectionSource());

        EmprestimoRepositoryORMLite emprestimos =
            new EmprestimoRepositoryORMLite(
                banco.getConnectionSource());

        ReservaRepositoryORMLite reservas =
            new ReservaRepositoryORMLite(
                banco.getConnectionSource());

        AcervoService acervoService =
            new AcervoService(
                acervo,
                banco.getGerenciadorTransacao());

        LeitorService leitorService =
            new LeitorService(
                leitores,
                banco.getGerenciadorTransacao());

        EmprestimoService emprestimoService =
            new EmprestimoService(
                emprestimos,
                leitores,
                acervo,
                reservas,
                banco.getGerenciadorTransacao());

        ReservaService reservaService =
            new ReservaService(
                reservas,
                leitores,
                acervo,
                emprestimos,
                banco.getGerenciadorTransacao());

        return new BibliotecaController(
            new CatalogoController(acervoService),
            new LeitorController(leitorService),
            new CirculacaoController(
                emprestimoService,
                reservaService)
        );
    }

    public static void main(String[] args) throws Exception {

        total = 0;

        Path arquivo = Files.createTempFile(
            "theoria-integracao-", ".db");

        try {

            try (ConexaoBanco banco =
                    new ConexaoBanco(arquivo.toString())) {

                BibliotecaController c =
                    criarController(banco);

                conferir(
                    c.consultarAcervo().isEmpty(),
                    "Acervo comeca vazio"
                );

                c.cadastrarLivro(
                    999, "Dom Casmurro",
                    "Machado de Assis",
                    1899, "123", 256
                );

                c.cadastrarMangaHQ(
                    999, "One Piece",
                    "Eiichiro Oda",
                    1997, 1, "Panini", "Mangá"
                );

                c.cadastrarMangaHQ(
                    999, "Watchmen",
                    "Alan Moore",
                    1986, 1, "DC", "HQ"
                );

                conferir(
                    c.consultarAcervo().size() == 3,
                    "Cadastro das tres categorias"
                );

                Livro livro = (Livro)
                    c.pesquisarMaterial("Dom Casmurro")
                        .get(0);

                ItemAcervo manga =
                    c.pesquisarMaterial("One Piece")
                        .get(0);

                ItemAcervo hq =
                    c.pesquisarMaterial("Watchmen")
                        .get(0);

                conferir(
                    livro.getId() > 0 &&
                    manga.getId() > 0 &&
                    hq.getId() > 0 &&
                    livro.getId() != manga.getId() &&
                    livro.getId() != hq.getId() &&
                    manga.getId() != hq.getId() &&
                    livro.getId() != 999 &&
                    manga.getId() != 999 &&
                    hq.getId() != 999,
                    "IDs automaticos e unicos"
                );

                rejeitar(
                    () -> c.cadastrarLivro(
                        0, "Invalido", "Autor",
                        2020, "123", -1),
                    "Paginas negativas rejeitadas"
                );

                rejeitar(
                    () -> c.cadastrarMangaHQ(
                        0, "Invalido", "Autor",
                        2020, 1, "Editora", "Invalido"),
                    "Categoria invalida rejeitada"
                );

                conferir(
                    c.calcularPrazo(livro.getId()) == 14 &&
                    c.calcularPrazo(manga.getId()) == 7 &&
                    c.calcularPrazo(hq.getId()) == 7,
                    "Prazos polimorficos corretos"
                );

                livro.setNumeroPaginas(300);

                conferir(
                    c.atualizarMaterial(livro),
                    "Atualizacao por ID persistido"
                );

                conferir(
                    c.removerMaterial(manga.getId()),
                    "Inativacao do material"
                );

                c.consultarAcervo().clear();

                conferir(
                    c.consultarAcervo().size() == 3,
                    "Historico preservado"
                );
            }

            // Abre novamente o mesmo banco.

            try (ConexaoBanco banco =
                    new ConexaoBanco(arquivo.toString())) {

                BibliotecaController c =
                    criarController(banco);

                conferir(
                    c.consultarAcervo().size() == 3,
                    "Dados preservados apos reiniciar"
                );

                Livro livro = (Livro)
                    c.pesquisarMaterial("Dom Casmurro")
                        .get(0);

                conferir(
                    livro.getNumeroPaginas() == 300,
                    "Edicao persistida no SQLite"
                );

                ItemAcervo manga =
                    c.pesquisarMaterial("One Piece")
                        .get(0);

                conferir(
                    !manga.isAtivo() &&
                    !manga.isDisponivel(),
                    "Inativacao persistida no SQLite"
                );
            }

            System.out.println();
            System.out.println(
                total + " testes aprovados."
            );

        } finally {
            Files.deleteIfExists(arquivo);
        }
    }
}
