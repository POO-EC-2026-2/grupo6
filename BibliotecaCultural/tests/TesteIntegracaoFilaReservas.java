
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

/**
 * Testa a integração entre empréstimos e a fila FIFO de reservas.
 */
public class TesteIntegracaoFilaReservas {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-integracao-fila-",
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

                ReservaService reservaService =
                    new ReservaService(
                        reservaRepository,
                        leitorRepository,
                        acervoRepository,
                        emprestimoRepository,
                        banco.getGerenciadorTransacao()
                    );

                testarFluxoFIFO(
                    leitorService,
                    acervoService,
                    emprestimoService,
                    reservaService
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE INTEGRACAO DA FILA PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarFluxoFIFO(
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos,
            ReservaService reservas
    ) {

        LocalDate hoje = LocalDate.now();

        Leitor titularInicial = leitores.cadastrar(
            "Leitor Inicial",
            "inicial@theoria.com"
        );

        Leitor primeiroDaFila = leitores.cadastrar(
            "Primeiro da Fila",
            "primeiro@theoria.com"
        );

        Leitor segundoDaFila = leitores.cadastrar(
            "Segundo da Fila",
            "segundo@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Integração FIFO",
            "Autor de Teste",
            2025,
            "9780000009876",
            250
        );

        ItemAcervo material = acervo.cadastrar(livro);

        // O leitor inicial retira o material.
        Emprestimo emprestimoInicial =
            emprestimos.realizarEmprestimo(
                titularInicial.getId(),
                material.getId(),
                hoje
            );

        verificar(
            emprestimoInicial != null,
            "O empréstimo inicial deveria ser criado."
        );

        // Dois leitores entram na fila enquanto o material está emprestado.
        Reserva primeiraReserva = reservas.realizarReserva(
            primeiroDaFila.getId(),
            material.getId(),
            hoje
        );

        Reserva segundaReserva = reservas.realizarReserva(
            segundoDaFila.getId(),
            material.getId(),
            hoje
        );

        verificar(
            primeiraReserva.getStatus() == StatusReserva.AGUARDANDO,
            "A primeira reserva deve aguardar enquanto há empréstimo."
        );

        verificar(
            segundaReserva.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva deve aguardar enquanto há empréstimo."
        );

        // A devolução deve disponibilizar somente a primeira reserva.
        emprestimos.registrarDevolucao(
            emprestimoInicial.getId(),
            hoje
        );

        Reserva primeiraAtualizada = reservas.buscarReservaPorId(
            primeiraReserva.getId()
        ).orElseThrow(() ->
            new AssertionError("Primeira reserva não encontrada.")
        );

        Reserva segundaAtualizada = reservas.buscarReservaPorId(
            segundaReserva.getId()
        ).orElseThrow(() ->
            new AssertionError("Segunda reserva não encontrada.")
        );

        verificar(
            primeiraAtualizada.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deve ser disponibilizada."
        );

        verificar(
            segundaAtualizada.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva não deve ultrapassar a primeira."
        );

        System.out.println(
            "OK: devolução disponibiliza a primeira reserva FIFO."
        );

        // O segundo leitor não pode retirar antes do primeiro.
        boolean segundoBloqueado = false;

        try {
            emprestimos.realizarEmprestimo(
                segundoDaFila.getId(),
                material.getId(),
                hoje
            );

        } catch (RegraNegocioException erro) {
            segundoBloqueado = true;
        }

        verificar(
            segundoBloqueado,
            "O segundo leitor não pode retirar antes do primeiro."
        );

        System.out.println(
            "OK: retirada antecipada pelo segundo leitor bloqueada."
        );

        // O titular da primeira reserva pode retirar o material.
        Emprestimo emprestimoPrimeiro =
            emprestimos.realizarEmprestimo(
                primeiroDaFila.getId(),
                material.getId(),
                hoje
            );

        verificar(
            emprestimoPrimeiro != null,
            "O titular da primeira reserva deveria retirar o material."
        );

        primeiraAtualizada = reservas.buscarReservaPorId(
            primeiraReserva.getId()
        ).orElseThrow(() ->
            new AssertionError("Primeira reserva não encontrada.")
        );

        verificar(
            primeiraAtualizada.getStatus() == StatusReserva.ATENDIDA,
            "A primeira reserva deve passar para ATENDIDA."
        );

        System.out.println(
            "OK: primeira reserva atendida após retirada."
        );

        // A segunda reserva só deve ser liberada na próxima devolução.
        emprestimos.registrarDevolucao(
            emprestimoPrimeiro.getId(),
            hoje
        );

        segundaAtualizada = reservas.buscarReservaPorId(
            segundaReserva.getId()
        ).orElseThrow(() ->
            new AssertionError("Segunda reserva não encontrada.")
        );

        verificar(
            segundaAtualizada.getStatus() == StatusReserva.DISPONIVEL,
            "A segunda reserva deve ser disponibilizada agora."
        );

        System.out.println(
            "OK: segunda reserva liberada após nova devolução."
        );

        // O segundo leitor finalmente pode retirar o material.
        Emprestimo emprestimoSegundo =
            emprestimos.realizarEmprestimo(
                segundoDaFila.getId(),
                material.getId(),
                hoje
            );

        verificar(
            emprestimoSegundo != null,
            "O titular da segunda reserva deveria retirar o material."
        );

        segundaAtualizada = reservas.buscarReservaPorId(
            segundaReserva.getId()
        ).orElseThrow(() ->
            new AssertionError("Segunda reserva não encontrada.")
        );

        verificar(
            segundaAtualizada.getStatus() == StatusReserva.ATENDIDA,
            "A segunda reserva deve passar para ATENDIDA."
        );

        System.out.println(
            "OK: segunda reserva atendida corretamente."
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
