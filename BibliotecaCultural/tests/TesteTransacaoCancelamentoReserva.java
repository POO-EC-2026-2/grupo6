
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.time.LocalDate;

import exception.RepositorioException;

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
import service.leitor.LeitorService;
import service.reserva.ReservaService;

/**
 * Testa o rollback do cancelamento de uma reserva
 * quando ocorre uma falha durante a atualização da fila.
 */
public class TesteTransacaoCancelamentoReserva {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-cancelamento-reserva-",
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

                testarRollbackCancelamento(
                    banco,
                    leitores,
                    acervo,
                    reservas
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE ROLLBACK DO CANCELAMENTO "
                + "DE RESERVA PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackCancelamento(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) throws Exception {

        LocalDate hoje = LocalDate.now();

        Leitor primeiroLeitor = leitores.cadastrar(
            "Primeiro Leitor Rollback Cancelamento",
            "rollback.cancelamento1@theoria.com"
        );

        Leitor segundoLeitor = leitores.cadastrar(
            "Segundo Leitor Rollback Cancelamento",
            "rollback.cancelamento2@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Rollback Cancelamento Reserva",
            "Autor de Teste",
            2020,
            "9780000000666",
            200
        );

        ItemAcervo material = acervo.cadastrar(livro);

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

        verificar(
            primeira.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deveria estar disponível."
        );

        verificar(
            segunda.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva deveria estar aguardando."
        );

        /*
         * Prepara a disponibilidade do material para que
         * a atualização dele aconteça durante o cancelamento.
         */
        ItemAcervo materialPreparado = acervo.buscarPorId(
            material.getId()
        ).orElseThrow(() ->
            new AssertionError("Material não encontrado.")
        );

        materialPreparado.setDisponivel(true);

        verificar(
            acervo.atualizar(materialPreparado),
            "Não foi possível preparar o material para o teste."
        );

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            reservas.cancelarReserva(primeira.getId());

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha durante a atualização da fila detectada."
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

        Reserva primeiraAtualizada =
            reservas.buscarReservaPorId(
                primeira.getId()
            ).orElseThrow(() ->
                new AssertionError("Primeira reserva não encontrada.")
            );

        Reserva segundaAtualizada =
            reservas.buscarReservaPorId(
                segunda.getId()
            ).orElseThrow(() ->
                new AssertionError("Segunda reserva não encontrada.")
            );

        ItemAcervo materialAtualizado =
            acervo.buscarPorId(material.getId())
                .orElseThrow(() ->
                    new AssertionError("Material não encontrado.")
                );

        verificar(
            primeiraAtualizada.getStatus()
                == StatusReserva.DISPONIVEL,
            "A primeira reserva deveria voltar para DISPONIVEL."
        );

        verificar(
            segundaAtualizada.getStatus()
                == StatusReserva.AGUARDANDO,
            "A segunda reserva deveria voltar para AGUARDANDO."
        );

        verificar(
            materialAtualizado.isDisponivel(),
            "A disponibilidade do material deveria ser restaurada."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).size() == 2,
            "O histórico deveria preservar as duas reservas."
        );

        System.out.println(
            "OK: primeira reserva voltou para DISPONIVEL."
        );

        System.out.println(
            "OK: segunda reserva voltou para AGUARDANDO."
        );

        System.out.println(
            "OK: disponibilidade do material foi restaurada."
        );

        System.out.println(
            "OK: histórico das reservas foi preservado."
        );

        System.out.println(
            "OK: transação encerrada após rollback."
        );
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_cancelamento_reserva "
            + "BEFORE UPDATE ON material "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante cancelamento da reserva'); "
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
                "DROP TRIGGER IF EXISTS falha_cancelamento_reserva"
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
