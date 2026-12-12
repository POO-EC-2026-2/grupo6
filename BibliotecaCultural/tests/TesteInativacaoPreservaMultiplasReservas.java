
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

public class TesteInativacaoPreservaMultiplasReservas {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-multiplas-reservas-",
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

                testarPreservacao(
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
            "TODOS OS TESTES DE MULTIPLAS RESERVAS PASSARAM!"
        );
    }

    private static void testarPreservacao(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) throws Exception {

        LocalDate hoje = LocalDate.now();

        Leitor primeiroLeitor = leitores.cadastrar(
            "Primeiro Leitor Multiplas Reservas",
            "primeiro.multiplas@theoria.com"
        );

        Leitor segundoLeitor = leitores.cadastrar(
            "Segundo Leitor Multiplas Reservas",
            "segundo.multiplas@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Multiplas Reservas",
            "Autor de Teste",
            2024,
            "9780000000997",
            310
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
            "A primeira reserva deveria estar DISPONIVEL."
        );

        verificar(
            segunda.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva deveria estar AGUARDANDO."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).size() == 2,
            "Deveriam existir duas reservas antes da inativação."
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
            "As duas reservas deveriam continuar no histórico."
        );

        Reserva primeiraPreservada =
            reservas.buscarReservaPorId(
                primeira.getId()
            ).orElseThrow(() ->
                new AssertionError("Primeira reserva não encontrada.")
            );

        Reserva segundaPreservada =
            reservas.buscarReservaPorId(
                segunda.getId()
            ).orElseThrow(() ->
                new AssertionError("Segunda reserva não encontrada.")
            );

        verificar(
            primeiraPreservada.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deveria continuar DISPONIVEL."
        );

        verificar(
            segundaPreservada.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva deveria continuar AGUARDANDO."
        );

        verificar(
            primeiraPreservada.getLeitor().getId()
                == primeiroLeitor.getId(),
            "O vínculo da primeira reserva deveria ser preservado."
        );

        verificar(
            segundaPreservada.getLeitor().getId()
                == segundoLeitor.getId(),
            "O vínculo da segunda reserva deveria ser preservado."
        );

        verificar(
            primeiraPreservada.getMaterial().getId()
                == material.getId()
            && segundaPreservada.getMaterial().getId()
                == material.getId(),
            "Os vínculos com o material deveriam ser preservados."
        );

        verificar(
            hoje.equals(primeiraPreservada.getDataSolicitacao()),
            "A data da primeira reserva deveria ser preservada."
        );

        verificar(
            hoje.plusDays(1).equals(
                segundaPreservada.getDataSolicitacao()
            ),
            "A data da segunda reserva deveria ser preservada."
        );

        verificar(
            reservas.consultarFila(material.getId()).isEmpty(),
            "A fila de material inativo deveria estar vazia."
        );

        verificarRegistroNoBanco(
            banco,
            primeira.getId(),
            primeiroLeitor.getId(),
            material.getId(),
            "DISPONIVEL",
            hoje
        );

        verificarRegistroNoBanco(
            banco,
            segunda.getId(),
            segundoLeitor.getId(),
            material.getId(),
            "AGUARDANDO",
            hoje.plusDays(1)
        );

        System.out.println(
            "OK: duas reservas preservadas no histórico."
        );

        System.out.println(
            "OK: status DISPONIVEL preservado."
        );

        System.out.println(
            "OK: status AGUARDANDO preservado."
        );

        System.out.println(
            "OK: vínculos e datas das duas reservas preservados."
        );

        System.out.println(
            "OK: fila de atendimento vazia após inativação."
        );

        System.out.println(
            "OK: os dois registros permanecem no SQLite."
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
                "A reserva deveria continuar no banco."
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
                "O status deveria permanecer preservado no banco."
            );

            verificar(
                data.toString().equals(
                    rs.getString("data_solicitacao")
                ),
                "A data deveria permanecer preservada no banco."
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
