
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import controller.CirculacaoController;

import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Livro;
import model.Reserva;
import model.StatusEmprestimo;
import model.StatusReserva;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;
import service.reserva.ReservaService;

public class TesteCirculacaoController {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-circulacao-controller-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                LeitorRepositoryORMLite leitorRepository =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoRepositoryORMLite acervoRepository =
                    new AcervoRepositoryORMLite(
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

                LeitorService leitorService = new LeitorService(
                    leitorRepository,
                    banco.getGerenciadorTransacao()
                );

                AcervoService acervoService = new AcervoService(
                    acervoRepository,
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

                CirculacaoController controller =
                    new CirculacaoController(
                        emprestimoService,
                        reservaService
                    );

                testarOperacoesEmprestimo(
                    controller,
                    leitorService,
                    acervoService
                );

                testarOperacoesReserva(
                    controller,
                    leitorService,
                    acervoService
                );

                testarConstrutor();

            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DO CIRCULACAOCONTROLLER "
                + "FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarOperacoesEmprestimo(
            CirculacaoController controller,
            LeitorService leitores,
            AcervoService acervo
    ) {

        Leitor leitor = leitores.cadastrar(
            "João da Silva",
            "joao.controller@email.com"
        );

        Livro livro = new Livro(
            "Clean Code",
            "Robert C. Martin",
            2008,
            "9780132350884",
            464
        );

        ItemAcervo material = acervo.cadastrar(livro);

        LocalDate dataEmprestimo = LocalDate.of(2026, 12, 1);

        Emprestimo emprestimo = controller.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            dataEmprestimo
        );

        verificar(
            emprestimo.getId() > 0,
            "O empréstimo deve receber um ID gerado pelo banco."
        );

        verificar(
            emprestimo.getStatus() == StatusEmprestimo.ATIVO,
            "O empréstimo deve ser registrado como ativo."
        );

        verificar(
            controller.buscarEmprestimoPorId(
                emprestimo.getId()
            ).isPresent(),
            "O controller deve localizar o empréstimo pelo ID."
        );

        verificar(
            controller.listarEmprestimosPorLeitor(
                leitor.getId()
            ).size() == 1,
            "O controller deve listar empréstimos do leitor."
        );

        verificar(
            controller.listarEmprestimosAtivos().size() == 1,
            "O controller deve listar empréstimos ativos."
        );

        verificar(
            controller.listarEmprestimosAtrasados(
                LocalDate.of(2026, 12, 20)
            ).size() == 1,
            "O controller deve listar empréstimos atrasados."
        );

        verificar(
            controller.consultarHistoricoPorLeitor(
                leitor.getId()
            ).size() == 1,
            "O controller deve consultar o histórico do leitor."
        );

        verificar(
            controller.consultarHistoricoPorMaterial(
                material.getId()
            ).size() == 1,
            "O controller deve consultar o histórico do material."
        );

        Emprestimo devolvido = controller.registrarDevolucao(
            emprestimo.getId(),
            LocalDate.of(2026, 12, 10)
        );

        verificar(
            devolvido.getStatus() == StatusEmprestimo.DEVOLVIDO,
            "O controller deve registrar a devolução."
        );

        verificar(
            controller.listarEmprestimosAtivos().isEmpty(),
            "Não deve restar empréstimo ativo após a devolução."
        );

        verificar(
            controller.consultarHistoricoPorLeitor(
                leitor.getId()
            ).size() == 1,
            "O histórico deve preservar o empréstimo devolvido."
        );

        System.out.println(
            "OK: operações e consultas de empréstimos."
        );
    }

    private static void testarOperacoesReserva(
            CirculacaoController controller,
            LeitorService leitores,
            AcervoService acervo
    ) {

        Leitor leitor = leitores.cadastrar(
            "Maria Oliveira",
            "maria.controller@email.com"
        );

        Livro livro = new Livro(
            "Domain Driven Design",
            "Eric Evans",
            2003,
            "9780321125217",
            560
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Reserva reserva = controller.realizarReserva(
            leitor.getId(),
            material.getId(),
            LocalDate.of(2026, 12, 11)
        );

        verificar(
            reserva.getId() > 0,
            "A reserva deve receber um ID gerado pelo banco."
        );

        verificar(
            reserva.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deve ser disponibilizada."
        );

        verificar(
            controller.buscarReservaPorId(
                reserva.getId()
            ).isPresent(),
            "O controller deve localizar a reserva pelo ID."
        );

        verificar(
            controller.listarReservasPorLeitor(
                leitor.getId()
            ).size() == 1,
            "O controller deve listar reservas do leitor."
        );

        verificar(
            controller.listarReservasPorMaterial(
                material.getId()
            ).size() == 1,
            "O controller deve listar reservas do material."
        );

        verificar(
            controller.consultarFila(
                material.getId()
            ).isEmpty(),
            "Uma reserva DISPONIVEL não deve aparecer na fila "
            + "de espera."
        );

        verificar(
            controller.consultarProximaReserva(
                material.getId()
            ).isPresent(),
            "O controller deve consultar a próxima reserva."
        );

        controller.cancelarReserva(reserva.getId());

        Reserva cancelada = controller.buscarReservaPorId(
            reserva.getId()
        ).orElseThrow(() ->
            new AssertionError("A reserva cancelada não foi encontrada.")
        );

        verificar(
            cancelada.getStatus() == StatusReserva.CANCELADA,
            "O controller deve cancelar a reserva."
        );

        verificar(
            controller.consultarProximaReserva(
                material.getId()
            ).isEmpty(),
            "Não deve existir próxima reserva após o cancelamento."
        );

        ItemAcervo materialAtualizado = acervo.buscarPorId(
            material.getId()
        ).orElseThrow(() ->
            new AssertionError("Material não encontrado.")
        );

        verificar(
            materialAtualizado.isDisponivel(),
            "O material deve voltar a ficar disponível."
        );

        System.out.println(
            "OK: operações e consultas de reservas."
        );
    }

    private static void testarConstrutor() {

        boolean servicoNuloBloqueado = false;

        try {
            new CirculacaoController(null, null);
        } catch (IllegalArgumentException erro) {
            servicoNuloBloqueado = true;
        }

        verificar(
            servicoNuloBloqueado,
            "O controller deve rejeitar serviços nulos."
        );

        System.out.println(
            "OK: validação das dependências do controller."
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
