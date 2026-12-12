
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.reserva.ReservaService;

public class TesteValidacoesConsultasReserva {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-validacoes-consultas-reserva-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                GerenciadorTransacao transacao =
                    banco.getGerenciadorTransacao();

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

                ReservaService reservas = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    transacao
                );

                testarConsultasPorId(reservas);
                testarConsultasDeFila(reservas);
                testarAtualizacaoFila(reservas);
                testarAusenciaDeTransacao(transacao);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE VALIDACAO DAS CONSULTAS "
                + "DE RESERVAS PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarConsultasPorId(
            ReservaService reservas
    ) {

        esperarIllegalArgument(
            () -> reservas.buscarReservaPorId(0),
            "ID zero deveria ser rejeitado na busca por reserva."
        );

        esperarIllegalArgument(
            () -> reservas.listarReservasPorLeitor(-1),
            "ID negativo deveria ser rejeitado na listagem por leitor."
        );

        esperarIllegalArgument(
            () -> reservas.listarReservasPorMaterial(0),
            "ID zero deveria ser rejeitado na listagem por material."
        );

        esperarIllegalArgument(
            () -> reservas.cancelarReserva(-1),
            "ID negativo deveria ser rejeitado no cancelamento."
        );

        System.out.println(
            "OK: validação de IDs nas consultas de reservas."
        );
    }

    private static void testarConsultasDeFila(
            ReservaService reservas
    ) {

        esperarIllegalArgument(
            () -> reservas.consultarFila(0),
            "ID zero deveria ser rejeitado na consulta da fila."
        );

        esperarIllegalArgument(
            () -> reservas.consultarProximaReserva(-1),
            "ID negativo deveria ser rejeitado na consulta "
            + "da próxima reserva."
        );

        System.out.println(
            "OK: validação de IDs nas consultas da fila."
        );
    }

    private static void testarAtualizacaoFila(
            ReservaService reservas
    ) {

        esperarIllegalArgument(
            () -> reservas.atualizarFila(0),
            "ID zero deveria ser rejeitado na atualização da fila."
        );

        esperarIllegalArgument(
            () -> reservas.atualizarFila(-1),
            "ID negativo deveria ser rejeitado na atualização da fila."
        );

        System.out.println(
            "OK: validação de IDs na atualização da fila."
        );
    }

    private static void testarAusenciaDeTransacao(
            GerenciadorTransacao transacao
    ) {

        verificar(
            !transacao.isTransacaoAtiva(),
            "Consultas com IDs inválidos não devem iniciar "
            + "uma transação."
        );

        System.out.println(
            "OK: nenhuma transação iniciada por operação inválida."
        );
    }

    private static void esperarIllegalArgument(
            Runnable operacao,
            String mensagem
    ) {

        boolean rejeitado = false;

        try {
            operacao.run();

        } catch (IllegalArgumentException erro) {
            rejeitado = true;
        }

        verificar(rejeitado, mensagem);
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
