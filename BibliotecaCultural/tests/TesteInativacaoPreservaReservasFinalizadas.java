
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

public class TesteInativacaoPreservaReservasFinalizadas {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-reservas-finalizadas-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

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

                testarPreservacao(
                    banco,
                    leitores,
                    acervo,
                    emprestimos,
                    reservas
                );
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE RESERVAS FINALIZADAS PASSARAM!"
        );
    }

    private static void testarPreservacao(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos,
            ReservaService reservas
    ) throws Exception {

        LocalDate hoje = LocalDate.now();

        Leitor leitorCancelamento = leitores.cadastrar(
            "Leitor Reserva Cancelada",
            "cancelada.finalizada@theoria.com"
        );

        Leitor leitorAtendimento = leitores.cadastrar(
            "Leitor Reserva Atendida",
            "atendida.finalizada@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Reservas Finalizadas",
            "Autor de Teste",
            2024,
            "9780000000996",
            320
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Reserva cancelada = reservas.realizarReserva(
            leitorCancelamento.getId(),
            material.getId(),
            hoje
        );

        verificar(
            cancelada.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deveria estar DISPONIVEL."
        );

        reservas.cancelarReserva(cancelada.getId());

        Reserva canceladaConfirmada =
            reservas.buscarReservaPorId(
                cancelada.getId()
            ).orElseThrow(() ->
                new AssertionError("Reserva cancelada não encontrada.")
            );

        verificar(
            canceladaConfirmada.getStatus()
                == StatusReserva.CANCELADA,
            "A reserva deveria estar CANCELADA."
        );

        Reserva atendida = reservas.realizarReserva(
            leitorAtendimento.getId(),
            material.getId(),
            hoje.plusDays(1)
        );

        verificar(
            atendida.getStatus() == StatusReserva.DISPONIVEL,
            "A segunda reserva deveria ficar DISPONIVEL."
        );

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitorAtendimento.getId(),
            material.getId(),
            hoje
        );

        verificar(
            emprestimo != null,
            "O empréstimo da reserva deveria ser realizado."
        );

        Reserva atendidaConfirmada =
            reservas.buscarReservaPorId(
                atendida.getId()
            ).orElseThrow(() ->
                new AssertionError("Reserva atendida não encontrada.")
            );

        verificar(
            atendidaConfirmada.getStatus()
                == StatusReserva.ATENDIDA,
            "A reserva deveria estar ATENDIDA."
        );

        verificar(
            acervo.inativar(material.getId()),
            "A inativação deveria ser realizada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        List<Reserva> historico =
            reservas.listarReservasPorMaterial(
                material.getId()
            );

        verificar(
            historico.size() == 2,
            "As duas reservas finalizadas deveriam permanecer no histórico."
        );

        Reserva canceladaDepois =
            reservas.buscarReservaPorId(
                cancelada.getId()
            ).orElseThrow(() ->
                new AssertionError("Reserva cancelada foi perdida.")
            );

        Reserva atendidaDepois =
            reservas.buscarReservaPorId(
                atendida.getId()
            ).orElseThrow(() ->
                new AssertionError("Reserva atendida foi perdida.")
            );

        verificar(
            canceladaDepois.getStatus() == StatusReserva.CANCELADA,
            "O status CANCELADA deveria ser preservado."
        );

        verificar(
            atendidaDepois.getStatus() == StatusReserva.ATENDIDA,
            "O status ATENDIDA deveria ser preservado."
        );

        verificar(
            canceladaDepois.getLeitor().getId()
                == leitorCancelamento.getId(),
            "O leitor da reserva cancelada deveria ser preservado."
        );

        verificar(
            atendidaDepois.getLeitor().getId()
                == leitorAtendimento.getId(),
            "O leitor da reserva atendida deveria ser preservado."
        );

        verificar(
            canceladaDepois.getMaterial().getId()
                == material.getId()
            && atendidaDepois.getMaterial().getId()
                == material.getId(),
            "Os vínculos com o material deveriam ser preservados."
        );

        verificar(
            hoje.equals(canceladaDepois.getDataSolicitacao()),
            "A data da reserva cancelada deveria ser preservada."
        );

        verificar(
            hoje.plusDays(1).equals(
                atendidaDepois.getDataSolicitacao()
            ),
            "A data da reserva atendida deveria ser preservada."
        );

        verificar(
            reservas.consultarFila(material.getId()).isEmpty(),
            "A fila deveria estar vazia após a inativação."
        );

        verificarRegistroNoBanco(
            banco,
            cancelada.getId(),
            leitorCancelamento.getId(),
            material.getId(),
            "CANCELADA",
            hoje
        );

        verificarRegistroNoBanco(
            banco,
            atendida.getId(),
            leitorAtendimento.getId(),
            material.getId(),
            "ATENDIDA",
            hoje.plusDays(1)
        );

        System.out.println(
            "OK: reserva CANCELADA preservada."
        );

        System.out.println(
            "OK: reserva ATENDIDA preservada."
        );

        System.out.println(
            "OK: vínculos e datas preservados."
        );

        System.out.println(
            "OK: histórico das duas reservas preservado."
        );

        System.out.println(
            "OK: registros mantidos fisicamente no SQLite."
        );

        System.out.println(
            "OK: fila vazia após a inativação."
        );
    }

    private static void verificarRegistroNoBanco(
            ConexaoBanco banco,
            int reservaId,
            int leitorId,
            int materialId,
            String status,
            LocalDate data
    ) throws Exception {

        String sql =
            "SELECT id, leitor_id, material_id, "
            + "status, data_solicitacao "
            + "FROM reserva WHERE id = " + reservaId;

        try (java.sql.Statement st =
                banco.getConexaoJdbc().createStatement();
             java.sql.ResultSet rs = st.executeQuery(sql)) {

            verificar(
                rs.next(),
                "A reserva deveria continuar no SQLite."
            );

            verificar(
                rs.getInt("leitor_id") == leitorId,
                "O leitor deveria continuar associado."
            );

            verificar(
                rs.getInt("material_id") == materialId,
                "O material deveria continuar associado."
            );

            verificar(
                status.equals(rs.getString("status")),
                "O status deveria permanecer preservado no SQLite."
            );

            verificar(
                data.toString().equals(
                    rs.getString("data_solicitacao")
                ),
                "A data deveria permanecer preservada no SQLite."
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
