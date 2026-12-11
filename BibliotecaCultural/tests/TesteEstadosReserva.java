
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import exception.RegraNegocioException;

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

public class TesteEstadosReserva {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-estados-reserva-",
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

                testarEstados(
                    leitores,
                    acervo,
                    reservas,
                    emprestimos
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DOS ESTADOS DAS RESERVAS PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarEstados(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas,
            EmprestimoService emprestimos
    ) {

        LocalDate hoje = LocalDate.now();

        Leitor leitorEmprestimo = leitores.cadastrar(
            "Leitor Emprestimo",
            "emprestimo.estados@theoria.com"
        );

        Leitor primeiroLeitor = leitores.cadastrar(
            "Primeiro Leitor",
            "primeiro.estados@theoria.com"
        );

        Leitor segundoLeitor = leitores.cadastrar(
            "Segundo Leitor",
            "segundo.estados@theoria.com"
        );

        Leitor terceiroLeitor = leitores.cadastrar(
            "Terceiro Leitor",
            "terceiro.estados@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Estados de Reserva",
            "Autor de Teste",
            2020,
            "9780000000201",
            250
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Emprestimo emprestimoInicial =
            emprestimos.realizarEmprestimo(
                leitorEmprestimo.getId(),
                material.getId(),
                hoje
            );

        Reserva primeira = reservas.realizarReserva(
            primeiroLeitor.getId(),
            material.getId(),
            hoje
        );

        Reserva segunda = reservas.realizarReserva(
            segundoLeitor.getId(),
            material.getId(),
            hoje.plusDays(1)
        );

        Reserva terceira = reservas.realizarReserva(
            terceiroLeitor.getId(),
            material.getId(),
            hoje.plusDays(2)
        );

        verificar(
            primeira.getStatus() == StatusReserva.AGUARDANDO,
            "A primeira reserva deveria aguardar durante o empréstimo."
        );

        verificar(
            segunda.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva deveria aguardar."
        );

        verificar(
            terceira.getStatus() == StatusReserva.AGUARDANDO,
            "A terceira reserva deveria aguardar."
        );

        System.out.println(
            "OK: reservas aguardando durante empréstimo ativo."
        );

        reservas.cancelarReserva(primeira.getId());

        Reserva primeiraAtualizada = reservas.buscarReservaPorId(
            primeira.getId()
        ).orElseThrow(() ->
            new AssertionError("Primeira reserva não encontrada.")
        );

        verificar(
            primeiraAtualizada.getStatus() == StatusReserva.CANCELADA,
            "A reserva aguardando deveria ser cancelada."
        );

        boolean cancelamentoRepetidoBloqueado = false;

        try {
            reservas.cancelarReserva(primeira.getId());
        } catch (RegraNegocioException erro) {
            cancelamentoRepetidoBloqueado = true;
        }

        verificar(
            cancelamentoRepetidoBloqueado,
            "Uma reserva cancelada não pode ser cancelada novamente."
        );

        System.out.println(
            "OK: cancelamento de reserva aguardando e bloqueio de repetição."
        );

        emprestimos.registrarDevolucao(
            emprestimoInicial.getId(),
            hoje
        );

        Reserva segundaAtualizada = reservas.buscarReservaPorId(
            segunda.getId()
        ).orElseThrow(() ->
            new AssertionError("Segunda reserva não encontrada.")
        );

        verificar(
            segundaAtualizada.getStatus() == StatusReserva.DISPONIVEL,
            "A segunda reserva deveria ficar disponível."
        );

        System.out.println(
            "OK: reserva aguardando passa para disponível."
        );

        reservas.cancelarReserva(segunda.getId());

        segundaAtualizada = reservas.buscarReservaPorId(
            segunda.getId()
        ).orElseThrow(() ->
            new AssertionError("Segunda reserva não encontrada.")
        );

        Reserva terceiraAtualizada = reservas.buscarReservaPorId(
            terceira.getId()
        ).orElseThrow(() ->
            new AssertionError("Terceira reserva não encontrada.")
        );

        verificar(
            segundaAtualizada.getStatus() == StatusReserva.CANCELADA,
            "A reserva disponível deveria ser cancelada."
        );

        verificar(
            terceiraAtualizada.getStatus() == StatusReserva.DISPONIVEL,
            "A terceira reserva deveria ficar disponível."
        );

        System.out.println(
            "OK: cancelamento de reserva disponível libera a próxima."
        );

        Emprestimo emprestimoReserva =
            emprestimos.realizarEmprestimo(
                terceiroLeitor.getId(),
                material.getId(),
                hoje
            );

        verificar(
            emprestimoReserva != null,
            "O titular da reserva deveria conseguir retirar o material."
        );

        terceiraAtualizada = reservas.buscarReservaPorId(
            terceira.getId()
        ).orElseThrow(() ->
            new AssertionError("Terceira reserva não encontrada.")
        );

        verificar(
            terceiraAtualizada.getStatus() == StatusReserva.ATENDIDA,
            "A reserva deveria passar para ATENDIDA após a retirada."
        );

        boolean cancelamentoAtendidaBloqueado = false;

        try {
            reservas.cancelarReserva(terceira.getId());
        } catch (RegraNegocioException erro) {
            cancelamentoAtendidaBloqueado = true;
        }

        verificar(
            cancelamentoAtendidaBloqueado,
            "Uma reserva atendida não pode ser cancelada."
        );

        terceiraAtualizada = reservas.buscarReservaPorId(
            terceira.getId()
        ).orElseThrow(() ->
            new AssertionError("Terceira reserva não encontrada.")
        );

        verificar(
            terceiraAtualizada.getStatus() == StatusReserva.ATENDIDA,
            "A tentativa de cancelamento não deveria alterar o status."
        );

        System.out.println(
            "OK: reserva atendida e bloqueio de cancelamento."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).size() == 3,
            "O histórico deveria preservar as três reservas."
        );

        verificar(
            reservas.consultarFila(material.getId()).isEmpty(),
            "Não deveria haver reservas aguardando."
        );

        verificar(
            reservas.consultarProximaReserva(
                material.getId()
            ).isEmpty(),
            "Não deveria existir próxima reserva aguardando."
        );

        System.out.println(
            "OK: histórico preservado e fila sem reservas pendentes."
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
