
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import controller.BibliotecaController;
import controller.CatalogoController;
import controller.LeitorController;
import controller.CirculacaoController;

import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Reserva;
import model.StatusEmprestimo;
import model.StatusReserva;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.leitor.LeitorService;
import service.emprestimo.EmprestimoService;
import service.reserva.ReservaService;

public class TesteBibliotecaController {

    private static int total;

    public static void main(String[] args) throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-biblioteca-controller-",
            ".db"
        );

        try {
            try (ConexaoBanco banco =
                    new ConexaoBanco(arquivo.toString())) {

                AcervoRepositoryORMLite acervoRepository =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                LeitorRepositoryORMLite leitorRepository =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                EmprestimoRepositoryORMLite emprestimoRepository =
                    new EmprestimoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                ReservaRepositoryORMLite reservaRepository =
                    new ReservaRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService acervoService = new AcervoService(
                    acervoRepository,
                    banco.getGerenciadorTransacao()
                );

                LeitorService leitorService = new LeitorService(
                    leitorRepository,
                    banco.getGerenciadorTransacao()
                );

                EmprestimoService emprestimoService =
                    new EmprestimoService(
                        emprestimoRepository,
                        leitorRepository,
                        acervoRepository,
                        reservaRepository,
                        banco.getGerenciadorTransacao()
                    );

                ReservaService reservaService = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    banco.getGerenciadorTransacao()
                );

                BibliotecaController controller =
                    new BibliotecaController(
                        new CatalogoController(acervoService),
                        new LeitorController(leitorService),
                        new CirculacaoController(
                            emprestimoService,
                            reservaService
                        )
                    );

                testarLeitores(controller);
                testarEmprestimos(controller);
                testarReservas(controller);

            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            total + " verificacoes da fachada aprovadas."
        );
        System.out.println(
            "TODOS OS TESTES DO BIBLIOTECACONTROLLER PASSARAM!"
        );
    }

    private static void testarLeitores(
            BibliotecaController controller
    ) {

        Leitor leitor = controller.cadastrarLeitor(
            "Carlos Silva",
            "carlos.fachada@email.com"
        );

        verificar(
            leitor != null && leitor.getId() > 0,
            "cadastro de leitor pela fachada"
        );

        verificar(
            controller.buscarLeitorPorId(
                leitor.getId()
            ).isPresent(),
            "busca de leitor por ID pela fachada"
        );

        verificar(
            controller.buscarLeitorPorEmail(
                "CARLOS.FACHADA@EMAIL.COM"
            ).isPresent(),
            "busca de leitor por e-mail pela fachada"
        );

        verificar(
            controller.listarLeitores().size() == 1,
            "listagem geral de leitores pela fachada"
        );

        verificar(
            controller.listarLeitoresAtivos().size() == 1,
            "listagem de leitores ativos pela fachada"
        );

        leitor.setNome("Carlos Silva Atualizado");

        verificar(
            controller.atualizarLeitor(leitor),
            "atualizacao de leitor pela fachada"
        );

        verificar(
            "Carlos Silva Atualizado".equals(
                controller.buscarLeitorPorId(
                    leitor.getId()
                ).get().getNome()
            ),
            "consulta dos dados atualizados do leitor"
        );

        System.out.println(
            "OK: delegacao das operacoes de leitores."
        );
    }

    private static void testarEmprestimos(
            BibliotecaController controller
    ) {

        Leitor leitor = controller.listarLeitoresAtivos().get(0);

        controller.cadastrarLivro(
            0,
            "Livro da Fachada",
            "Autor Teste",
            2020,
            "9780000000001",
            200
        );

        ItemAcervo material = controller.pesquisarMaterial(
            "Livro da Fachada"
        ).get(0);

        Emprestimo emprestimo = controller.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            LocalDate.of(2026, 12, 1)
        );

        verificar(
            emprestimo.getId() > 0,
            "realizacao de emprestimo pela fachada"
        );

        verificar(
            controller.buscarEmprestimoPorId(
                emprestimo.getId()
            ).isPresent(),
            "busca de emprestimo por ID pela fachada"
        );

        verificar(
            controller.listarEmprestimosPorLeitor(
                leitor.getId()
            ).size() == 1,
            "listagem de emprestimos por leitor pela fachada"
        );

        verificar(
            controller.listarEmprestimosAtivos().size() == 1,
            "listagem de emprestimos ativos pela fachada"
        );

        verificar(
            controller.listarEmprestimosAtrasados(
                LocalDate.of(2026, 12, 20)
            ).size() == 1,
            "listagem de emprestimos atrasados pela fachada"
        );

        verificar(
            controller.consultarHistoricoPorLeitor(
                leitor.getId()
            ).size() == 1,
            "historico de emprestimos por leitor pela fachada"
        );

        verificar(
            controller.consultarHistoricoPorMaterial(
                material.getId()
            ).size() == 1,
            "historico de emprestimos por material pela fachada"
        );

        Emprestimo devolvido = controller.registrarDevolucao(
            emprestimo.getId(),
            LocalDate.of(2026, 12, 10)
        );

        verificar(
            devolvido.getStatus() == StatusEmprestimo.DEVOLVIDO,
            "registro de devolucao pela fachada"
        );

        verificar(
            controller.listarEmprestimosAtivos().isEmpty(),
            "consulta de emprestimos ativos apos devolucao"
        );

        System.out.println(
            "OK: delegacao das operacoes de emprestimos."
        );
    }

    private static void testarReservas(
            BibliotecaController controller
    ) {

        Leitor leitor = controller.listarLeitoresAtivos().get(0);

        controller.cadastrarLivro(
            0,
            "Livro Reservado da Fachada",
            "Outro Autor",
            2021,
            "9780000000002",
            180
        );

        ItemAcervo material = controller.pesquisarMaterial(
            "Livro Reservado da Fachada"
        ).get(0);

        Reserva reserva = controller.realizarReserva(
            leitor.getId(),
            material.getId(),
            LocalDate.of(2026, 12, 11)
        );

        verificar(
            reserva.getId() > 0,
            "realizacao de reserva pela fachada"
        );

        verificar(
            reserva.getStatus() == StatusReserva.DISPONIVEL,
            "primeira reserva disponibilizada pela fachada"
        );

        verificar(
            controller.buscarReservaPorId(
                reserva.getId()
            ).isPresent(),
            "busca de reserva por ID pela fachada"
        );

        verificar(
            controller.listarReservasPorLeitor(
                leitor.getId()
            ).size() == 1,
            "listagem de reservas por leitor pela fachada"
        );

        verificar(
            controller.listarReservasPorMaterial(
                material.getId()
            ).size() == 1,
            "listagem de reservas por material pela fachada"
        );

        verificar(
            controller.consultarProximaReserva(
                material.getId()
            ).isPresent(),
            "consulta da proxima reserva pela fachada"
        );

        verificar(
            controller.consultarFila(
                material.getId()
            ).isEmpty(),
            "consulta da fila de espera pela fachada"
        );

        controller.cancelarReserva(reserva.getId());

        verificar(
            controller.buscarReservaPorId(
                reserva.getId()
            ).get().getStatus() == StatusReserva.CANCELADA,
            "cancelamento de reserva pela fachada"
        );

        verificar(
            !controller.consultarProximaReserva(
                material.getId()
            ).isPresent(),
            "consulta da proxima reserva apos cancelamento"
        );

        System.out.println(
            "OK: delegacao das operacoes de reservas."
        );
    }

    private static void verificar(
            boolean condicao,
            String mensagem
    ) {

        if (!condicao) {
            throw new AssertionError(
                "FALHOU: " + mensagem
            );
        }

        total++;

        System.out.println(
            "OK: " + mensagem
        );
    }
}
