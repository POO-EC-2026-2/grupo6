
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.time.LocalDate;

import exception.RepositorioException;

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

/**
 * Testa o rollback da devolução quando ocorre uma falha
 * ao disponibilizar a próxima reserva da fila.
 */
public class TesteTransacaoAtendimentoReserva {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-atendimento-reserva-",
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

                EmprestimoService emprestimos =
                    new EmprestimoService(
                        emprestimoRepository,
                        leitorRepository,
                        acervoRepository,
                        reservaRepository,
                        banco.getGerenciadorTransacao()
                    );

                ReservaService reservas = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    banco.getGerenciadorTransacao()
                );

                testarRollbackAtendimentoReserva(
                    banco,
                    leitores,
                    acervo,
                    emprestimos,
                    reservas
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE TRANSACAO DE ATENDIMENTO "
                + "DE RESERVA PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackAtendimentoReserva(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos,
            ReservaService reservas
    ) throws Exception {

        LocalDate hoje = LocalDate.now();

        Leitor leitorEmprestimo = leitores.cadastrar(
            "Leitor Emprestimo Rollback",
            "rollback.atendimento1@theoria.com"
        );

        Leitor leitorReserva = leitores.cadastrar(
            "Leitor Reserva Rollback",
            "rollback.atendimento2@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Teste Atendimento Reserva",
            "Autor de Teste",
            2020,
            "9780000000666",
            200
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitorEmprestimo.getId(),
            material.getId(),
            hoje
        );

        Reserva reserva = reservas.realizarReserva(
            leitorReserva.getId(),
            material.getId(),
            hoje
        );

        verificar(
            emprestimo.getStatus() == StatusEmprestimo.ATIVO,
            "O empréstimo deveria estar ativo."
        );

        verificar(
            reserva.getStatus() == StatusReserva.AGUARDANDO,
            "A reserva deveria começar aguardando."
        );

        verificar(
            !acervo.buscarPorId(material.getId())
                .orElseThrow(() ->
                    new AssertionError("Material não encontrado.")
                ).isDisponivel(),
            "O material deveria estar indisponível."
        );

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            emprestimos.registrarDevolucao(
                emprestimo.getId(),
                hoje
            );

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha ao disponibilizar a reserva detectada."
            );

        } finally {
            removerFalhaSimulada(banco);
        }

        verificar(
            falhaDetectada,
            "A falha simulada deveria ter sido detectada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada após o rollback."
        );

        Emprestimo emprestimoAtualizado =
            emprestimos.buscarEmprestimoPorId(
                emprestimo.getId()
            ).orElseThrow(() ->
                new AssertionError("Empréstimo não encontrado.")
            );

        Reserva reservaAtualizada =
            reservas.buscarReservaPorId(
                reserva.getId()
            ).orElseThrow(() ->
                new AssertionError("Reserva não encontrada.")
            );

        ItemAcervo materialAtualizado =
            acervo.buscarPorId(material.getId())
                .orElseThrow(() ->
                    new AssertionError("Material não encontrado.")
                );

        verificar(
            emprestimoAtualizado.getStatus()
                == StatusEmprestimo.ATIVO,
            "O empréstimo deveria continuar ativo após o rollback."
        );

        verificar(
            emprestimoAtualizado.getDataDevolucao() == null,
            "A data de devolução deveria continuar nula."
        );

        verificar(
            reservaAtualizada.getStatus()
                == StatusReserva.AGUARDANDO,
            "A reserva deveria continuar aguardando."
        );

        verificar(
            !materialAtualizado.isDisponivel(),
            "O material deveria continuar indisponível."
        );

        System.out.println(
            "OK: empréstimo permaneceu ATIVO."
        );

        System.out.println(
            "OK: data de devolução permaneceu nula."
        );

        System.out.println(
            "OK: reserva permaneceu AGUARDANDO."
        );

        System.out.println(
            "OK: material permaneceu indisponível."
        );

        System.out.println(
            "OK: transação encerrada após rollback."
        );
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_atualizacao_reserva_atendimento "
            + "BEFORE UPDATE ON reserva "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante atendimento da reserva'); "
            + "END;";

        try (Statement statement =
                banco.getConexaoJdbc().createStatement()) {

            statement.execute(sql);
        }
    }

    private static void removerFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        try (Statement statement =
                banco.getConexaoJdbc().createStatement()) {

            statement.execute(
                "DROP TRIGGER IF EXISTS "
                + "falha_atualizacao_reserva_atendimento"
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
