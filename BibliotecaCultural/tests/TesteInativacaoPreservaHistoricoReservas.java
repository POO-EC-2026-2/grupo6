
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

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

public class TesteInativacaoPreservaHistoricoReservas {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-historico-reservas-",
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

                ReservaService reservas = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    banco.getGerenciadorTransacao()
                );

                testarHistorico(
                    banco,
                    leitores,
                    acervo,
                    reservas
                );
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE HISTORICO DE RESERVAS PASSARAM!"
        );
    }

    private static void testarHistorico(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) throws Exception {

        Leitor leitor = leitores.cadastrar(
            "Leitor Historico Reservas",
            "historico.reservas@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Historico Reservas",
            "Autor de Teste",
            2023,
            "9780000000999",
            280
        );

        ItemAcervo material = acervo.cadastrar(livro);

        LocalDate hoje = LocalDate.now();

        Reserva reserva = reservas.realizarReserva(
            leitor.getId(),
            material.getId(),
            hoje
        );

        verificar(
            reserva.getId() > 0,
            "A reserva deveria receber um ID."
        );

        List<Reserva> historicoAntes =
            reservas.listarReservasPorMaterial(
                material.getId()
            );

        verificar(
            historicoAntes.size() == 1,
            "Deveria existir uma reserva antes da inativação."
        );

        verificar(
            historicoAntes.get(0).getStatus()
                == StatusReserva.DISPONIVEL,
            "A reserva deveria estar DISPONIVEL."
        );

        verificar(
            acervo.inativar(material.getId()),
            "A inativação deveria ser realizada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        List<Reserva> historicoDepois =
            reservas.listarReservasPorMaterial(
                material.getId()
            );

        verificar(
            historicoDepois.size() == 1,
            "O histórico deveria continuar contendo a reserva."
        );

        Reserva preservada = historicoDepois.get(0);

        verificar(
            preservada.getId() == reserva.getId(),
            "O ID da reserva deveria ser preservado."
        );

        verificar(
            preservada.getLeitor().getId() == leitor.getId(),
            "O vínculo com o leitor deveria ser preservado."
        );

        verificar(
            preservada.getMaterial().getId() == material.getId(),
            "O vínculo com o material deveria ser preservado."
        );

        verificar(
            hoje.equals(preservada.getDataSolicitacao()),
            "A data da solicitação deveria ser preservada."
        );

        verificar(
            preservada.getStatus() == StatusReserva.DISPONIVEL,
            "O status da reserva deveria ser preservado."
        );

        List<Reserva> historicoLeitor =
            reservas.listarReservasPorLeitor(leitor.getId());

        verificar(
            historicoLeitor.size() == 1,
            "O histórico do leitor deveria manter a reserva."
        );

        verificarRegistroNoBanco(
            banco,
            material.getId(),
            reserva.getId(),
            leitor.getId()
        );

        System.out.println(
            "OK: histórico consultável após a inativação."
        );

        System.out.println(
            "OK: identificador e status da reserva preservados."
        );

        System.out.println(
            "OK: vínculo com leitor e material preservado."
        );

        System.out.println(
            "OK: data da solicitação preservada."
        );

        System.out.println(
            "OK: histórico do leitor preservado."
        );

        System.out.println(
            "OK: registro mantido fisicamente no SQLite."
        );
    }

    private static void verificarRegistroNoBanco(
            ConexaoBanco banco,
            int materialId,
            int reservaId,
            int leitorId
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
                "A reserva deveria continuar no banco."
            );

            verificar(
                rs.getInt("leitor_id") == leitorId,
                "O leitor associado deveria continuar no banco."
            );

            verificar(
                rs.getInt("material_id") == materialId,
                "O material associado deveria continuar no banco."
            );

            verificar(
                "DISPONIVEL".equals(rs.getString("status")),
                "O status deveria continuar DISPONIVEL no banco."
            );

            verificar(
                LocalDate.now().toString().equals(
                    rs.getString("data_solicitacao")
                ),
                "A data da solicitação deveria continuar no banco."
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
