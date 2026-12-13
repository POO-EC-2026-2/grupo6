
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Livro;
import model.Reserva;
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

public class TesteFilaFIFOReservas {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-fila-fifo-",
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

                LeitorService leitores = new LeitorService(
                    leitorRepository,
                    banco.getGerenciadorTransacao()
                );

                AcervoService acervo = new AcervoService(
                    acervoRepository,
                    banco.getGerenciadorTransacao()
                );

                ReservaService reservas = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    banco.getGerenciadorTransacao()
                );

                EmprestimoService emprestimos =
                    new EmprestimoService(
                        emprestimoRepository,
                        leitorRepository,
                        acervoRepository,
                        reservaRepository,
                        banco.getGerenciadorTransacao()
                    );

                testarFilaCompleta(
                    leitores,
                    acervo,
                    reservas,
                    emprestimos
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DA FILA FIFO PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarFilaCompleta(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas,
            EmprestimoService emprestimos
    ) {

        LocalDate hoje = LocalDate.now();

        Leitor primeiroLeitor = leitores.cadastrar(
            "Leitor FIFO 1",
            "fifo1@theoria.com"
        );

        Leitor segundoLeitor = leitores.cadastrar(
            "Leitor FIFO 2",
            "fifo2@theoria.com"
        );

        Leitor terceiroLeitor = leitores.cadastrar(
            "Leitor FIFO 3",
            "fifo3@theoria.com"
        );

        Leitor quartoLeitor = leitores.cadastrar(
            "Leitor FIFO 4",
            "fifo4@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Teste FIFO",
            "Autor Teste",
            2020,
            "9780000000101",
            200
        );

        ItemAcervo material = acervo.cadastrar(livro);

        material.setDisponivel(false);
        acervo.atualizar(material);

        Reserva primeira = reservas.realizarReserva(
            primeiroLeitor.getId(),
            material.getId(),
            hoje.minusDays(3)
        );

        Reserva segunda = reservas.realizarReserva(
            segundoLeitor.getId(),
            material.getId(),
            hoje.minusDays(1)
        );

        Reserva terceira = reservas.realizarReserva(
            terceiroLeitor.getId(),
            material.getId(),
            hoje.minusDays(1)
        );

        Reserva quarta = reservas.realizarReserva(
            quartoLeitor.getId(),
            material.getId(),
            hoje
        );

        verificar(
            primeira.getId() < segunda.getId()
                && segunda.getId() < terceira.getId()
                && terceira.getId() < quarta.getId(),
            "Os IDs deveriam seguir a ordem de cadastro."
        );

        verificar(
            primeira.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deveria ser disponibilizada."
        );

        System.out.println(
            "OK: primeira reserva disponibilizada."
        );

        List<Reserva> fila = reservas.consultarFila(
            material.getId()
        );

        verificar(
            fila.size() == 3,
            "A fila deveria conter três reservas aguardando."
        );

        verificar(
            fila.get(0).getId() == segunda.getId(),
            "A reserva de data mais antiga deveria vir primeiro."
        );

        verificar(
            fila.get(1).getId() == terceira.getId(),
            "Reservas com mesma data deveriam respeitar o ID crescente."
        );

        verificar(
            fila.get(2).getId() == quarta.getId(),
            "A reserva de data mais recente deveria vir por último."
        );

        System.out.println(
            "OK: ordenação FIFO por data e desempate por ID."
        );

        reservas.cancelarReserva(primeira.getId());

        Reserva primeiraAtualizada = reservas.buscarReservaPorId(
            primeira.getId()
        ).orElseThrow(() ->
            new AssertionError("Primeira reserva não encontrada.")
        );

        Reserva segundaAtualizada = reservas.buscarReservaPorId(
            segunda.getId()
        ).orElseThrow(() ->
            new AssertionError("Segunda reserva não encontrada.")
        );

        verificar(
            primeiraAtualizada.getStatus() == StatusReserva.CANCELADA,
            "A primeira reserva deveria permanecer CANCELADA no histórico."
        );

        verificar(
            segundaAtualizada.getStatus() == StatusReserva.DISPONIVEL,
            "A segunda reserva deveria ser disponibilizada após o cancelamento."
        );

        verificar(
            reservas.consultarProximaReserva(material.getId())
                .orElseThrow(() ->
                    new AssertionError("Não existe próxima reserva.")
                ).getId() == segunda.getId(),
            "A reserva cancelada não deveria continuar na fila."
        );

        System.out.println(
            "OK: cancelamento libera a próxima reserva."
        );

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            segundoLeitor.getId(),
            material.getId(),
            hoje
        );

        verificar(
            emprestimo != null,
            "O titular da reserva deveria conseguir retirar o material."
        );

        segundaAtualizada = reservas.buscarReservaPorId(
            segunda.getId()
        ).orElseThrow(() ->
            new AssertionError("Segunda reserva não encontrada.")
        );

        verificar(
            segundaAtualizada.getStatus() == StatusReserva.ATENDIDA,
            "A reserva deveria passar para ATENDIDA após a retirada."
        );

        verificar(
            reservas.consultarProximaReserva(material.getId())
                .orElseThrow(() ->
                    new AssertionError("A terceira reserva deveria continuar na fila.")
                ).getId() == terceira.getId(),
            "A reserva atendida não deveria voltar para a fila."
        );

        System.out.println(
            "OK: reserva atendida não retorna à fila."
        );

        emprestimos.registrarDevolucao(
            emprestimo.getId(),
            hoje
        );

        Reserva terceiraAtualizada = reservas.buscarReservaPorId(
            terceira.getId()
        ).orElseThrow(() ->
            new AssertionError("Terceira reserva não encontrada.")
        );

        verificar(
            terceiraAtualizada.getStatus() == StatusReserva.DISPONIVEL,
            "A terceira reserva deveria ser disponibilizada após a devolução."
        );

        verificar(
            reservas.consultarProximaReserva(material.getId())
                .orElseThrow(() ->
                    new AssertionError("A terceira reserva deveria ser a próxima.")
                ).getId() == terceira.getId(),
            "A terceira reserva deveria ser a próxima da fila."
        );

        System.out.println(
            "OK: devolução libera a próxima reserva FIFO."
        );

        reservas.cancelarReserva(terceira.getId());

        Reserva quartaAtualizada = reservas.buscarReservaPorId(
            quarta.getId()
        ).orElseThrow(() ->
            new AssertionError("Quarta reserva não encontrada.")
        );

        terceiraAtualizada = reservas.buscarReservaPorId(
            terceira.getId()
        ).orElseThrow(() ->
            new AssertionError("Terceira reserva não encontrada.")
        );

        verificar(
            terceiraAtualizada.getStatus() == StatusReserva.CANCELADA,
            "A terceira reserva deveria permanecer CANCELADA."
        );

        verificar(
            quartaAtualizada.getStatus() == StatusReserva.DISPONIVEL,
            "A quarta reserva deveria ser disponibilizada."
        );

        verificar(
            reservas.consultarProximaReserva(material.getId())
                .orElseThrow(() ->
                    new AssertionError("A quarta reserva deveria ser a próxima.")
                ).getId() == quarta.getId(),
            "Reservas canceladas não deveriam ser selecionadas novamente."
        );

        verificar(
            reservas.listarReservasPorMaterial(material.getId()).size() == 4,
            "O histórico deveria preservar todas as quatro reservas."
        );

        System.out.println(
            "OK: canceladas permanecem no histórico e não retornam à fila."
        );

        System.out.println(
            "OK: fila avançou corretamente em todas as etapas."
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
