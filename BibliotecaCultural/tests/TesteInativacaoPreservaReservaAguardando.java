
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

public class TesteInativacaoPreservaReservaAguardando {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-reserva-aguardando-",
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
            "TODOS OS TESTES DE RESERVA AGUARDANDO PASSARAM!"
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

        Leitor leitorEmprestimo = leitores.cadastrar(
            "Leitor Emprestimo Ativo",
            "emprestimo.aguardando@theoria.com"
        );

        Leitor leitorReserva = leitores.cadastrar(
            "Leitor Reserva Aguardando",
            "reserva.aguardando@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Reserva Aguardando",
            "Autor de Teste",
            2024,
            "9780000000998",
            300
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
            reserva.getStatus() == StatusReserva.AGUARDANDO,
            "A reserva deveria estar AGUARDANDO durante o empréstimo."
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
            "A reserva deveria continuar no histórico."
        );

        Reserva preservada = historicoDepois.get(0);

        verificar(
            preservada.getId() == reserva.getId(),
            "O ID da reserva deveria ser preservado."
        );

        verificar(
            preservada.getStatus() == StatusReserva.AGUARDANDO,
            "O status deveria continuar AGUARDANDO."
        );

        verificar(
            preservada.getLeitor().getId() == leitorReserva.getId(),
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
            reservas.consultarFila(material.getId()).isEmpty(),
            "Material inativo não deveria manter fila de atendimento."
        );

        verificarRegistroNoBanco(
            banco,
            reserva.getId(),
            leitorReserva.getId(),
            material.getId()
        );

        Emprestimo emprestimoPreservado =
            emprestimos.buscarEmprestimoPorId(
                emprestimo.getId()
            ).orElseThrow(() ->
                new AssertionError(
                    "O empréstimo ativo deveria continuar no histórico."
                )
            );

        verificar(
            emprestimoPreservado.getMaterial().getId()
                == material.getId(),
            "O vínculo do empréstimo com o material deveria ser preservado."
        );

        System.out.println(
            "OK: reserva AGUARDANDO preservada após inativação."
        );

        System.out.println(
            "OK: identificador, leitor, material e data preservados."
        );

        System.out.println(
            "OK: reserva não aparece na fila de atendimento."
        );

        System.out.println(
            "OK: registro da reserva mantido no SQLite."
        );

        System.out.println(
            "OK: empréstimo ativo continua preservado."
        );
    }

    private static void verificarRegistroNoBanco(
            ConexaoBanco banco,
            int reservaId,
            int leitorId,
            int materialId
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
                "O leitor deveria continuar associado no banco."
            );

            verificar(
                rs.getInt("material_id") == materialId,
                "O material deveria continuar associado no banco."
            );

            verificar(
                "AGUARDANDO".equals(rs.getString("status")),
                "O status deveria continuar AGUARDANDO no banco."
            );

            verificar(
                LocalDate.now().toString().equals(
                    rs.getString("data_solicitacao")
                ),
                "A data deveria continuar preservada no banco."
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
