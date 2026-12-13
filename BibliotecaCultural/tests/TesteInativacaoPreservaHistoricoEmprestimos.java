
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Livro;
import model.StatusEmprestimo;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;

public class TesteInativacaoPreservaHistoricoEmprestimos {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-historico-emprestimos-",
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

                testarHistorico(
                    banco,
                    leitores,
                    acervo,
                    emprestimos
                );
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE HISTORICO DE EMPRESTIMOS PASSARAM!"
        );
    }

    private static void testarHistorico(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos
    ) throws Exception {

        Leitor leitor = leitores.cadastrar(
            "Leitor Historico Emprestimos",
            "historico.emprestimos@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Historico Emprestimos",
            "Autor de Teste",
            2022,
            "9780000000888",
            320
        );

        ItemAcervo material = acervo.cadastrar(livro);

        LocalDate hoje = LocalDate.now();

        Emprestimo emprestimo =
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                material.getId(),
                hoje
            );

        emprestimos.registrarDevolucao(
            emprestimo.getId(),
            hoje
        );

        List<Emprestimo> historicoAntes =
            emprestimos.consultarHistoricoPorMaterial(
                material.getId()
            );

        verificar(
            historicoAntes.size() == 1,
            "Deveria existir um registro no histórico antes da inativação."
        );

        verificar(
            historicoAntes.get(0).getStatus()
                == StatusEmprestimo.DEVOLVIDO,
            "O empréstimo deveria estar devolvido."
        );

        verificar(
            acervo.inativar(material.getId()),
            "A inativação deveria ser realizada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        List<Emprestimo> historicoDepois =
            emprestimos.consultarHistoricoPorMaterial(
                material.getId()
            );

        verificar(
            historicoDepois.size() == 1,
            "O histórico deveria continuar contendo um empréstimo."
        );

        Emprestimo preservado = historicoDepois.get(0);

        verificar(
            preservado.getId() == emprestimo.getId(),
            "O ID do empréstimo deveria ser preservado."
        );

        verificar(
            preservado.getLeitor().getId() == leitor.getId(),
            "O vínculo com o leitor deveria ser preservado."
        );

        verificar(
            preservado.getMaterial().getId() == material.getId(),
            "O vínculo com o material deveria ser preservado."
        );

        verificar(
            preservado.getStatus() == StatusEmprestimo.DEVOLVIDO,
            "O status do empréstimo deveria continuar devolvido."
        );

        verificar(
            hoje.equals(preservado.getDataDevolucao()),
            "A data de devolução deveria ser preservada."
        );

        verificarRegistroNoBanco(
            banco,
            material.getId(),
            emprestimo.getId(),
            leitor.getId()
        );

        System.out.println(
            "OK: histórico consultável após a inativação."
        );

        System.out.println(
            "OK: identificador e status do empréstimo preservados."
        );

        System.out.println(
            "OK: vínculo com leitor e material preservado."
        );

        System.out.println(
            "OK: data de devolução preservada."
        );

        System.out.println(
            "OK: registro mantido fisicamente no SQLite."
        );
    }

    private static void verificarRegistroNoBanco(
            ConexaoBanco banco,
            int materialId,
            int emprestimoId,
            int leitorId
    ) throws Exception {

        String sql =
            "SELECT id, leitor_id, material_id, status, data_devolucao "
            + "FROM emprestimo WHERE id = " + emprestimoId;

        try (java.sql.Statement st =
                banco.getConexaoJdbc().createStatement();
             java.sql.ResultSet rs = st.executeQuery(sql)) {

            verificar(
                rs.next(),
                "O empréstimo deveria continuar no banco."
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
                "DEVOLVIDO".equals(rs.getString("status")),
                "O status deveria continuar DEVOLVIDO no banco."
            );

            verificar(
                LocalDate.now().toString().equals(
                    rs.getString("data_devolucao")
                ),
                "A data de devolução deveria continuar no banco."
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
