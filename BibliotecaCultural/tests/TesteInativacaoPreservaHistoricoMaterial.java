
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;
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

public class TesteInativacaoPreservaHistoricoMaterial {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-preserva-historico-", ".db"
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

                testarPreservacao(
                    banco,
                    leitores,
                    acervo,
                    emprestimos
                );
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println(
            "TODOS OS TESTES DE PRESERVACAO DO HISTORICO PASSARAM!"
        );
    }

    private static void testarPreservacao(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos
    ) throws Exception {

        Leitor leitor = leitores.cadastrar(
            "Leitor Historico Material",
            "historico.material@theoria.com"
        );

        Livro livro = new Livro(
            "Livro com Historico",
            "Autor de Teste",
            2020,
            "9780000000777",
            250
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Emprestimo emprestimo =
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                material.getId(),
                LocalDate.now()
            );

        emprestimos.registrarDevolucao(
            emprestimo.getId(),
            LocalDate.now()
        );

        List<Emprestimo> historicoAntes =
            emprestimos.consultarHistoricoPorMaterial(
                material.getId()
            );

        verificar(
            historicoAntes.size() == 1,
            "Deveria existir um empréstimo no histórico."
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

        ItemAcervo materialInativo =
            acervo.buscarPorId(material.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "O material deveria continuar cadastrado."
                    )
                );

        verificar(
            !materialInativo.isAtivo(),
            "O material deveria estar inativo."
        );

        verificar(
            !materialInativo.isDisponivel(),
            "O material inativo não deveria estar disponível."
        );

        verificar(
            materialInativo instanceof Livro,
            "O material deveria continuar sendo um livro."
        );

        verificar(
            "9780000000777".equals(
                ((Livro) materialInativo).getIsbn()
            ),
            "O ISBN deveria permanecer preservado."
        );

        List<Emprestimo> historicoDepois =
            emprestimos.consultarHistoricoPorMaterial(
                material.getId()
            );

        verificar(
            historicoDepois.size() == 1,
            "O histórico deveria continuar contendo um empréstimo."
        );

        Emprestimo registroPreservado = historicoDepois.get(0);

        verificar(
            registroPreservado.getId() == emprestimo.getId(),
            "O identificador do empréstimo deveria ser preservado."
        );

        verificar(
            registroPreservado.getStatus()
                == StatusEmprestimo.DEVOLVIDO,
            "O status do empréstimo deveria permanecer devolvido."
        );

        verificar(
            registroPreservado.getMaterial().getId()
                == material.getId(),
            "O empréstimo deveria continuar associado ao material."
        );

        verificarRegistroBanco(
            banco,
            material.getId(),
            emprestimo.getId()
        );

        System.out.println(
            "OK: material inativado corretamente."
        );

        System.out.println(
            "OK: registro principal preservado."
        );

        System.out.println(
            "OK: dados específicos do livro preservados."
        );

        System.out.println(
            "OK: empréstimo histórico preservado."
        );

        System.out.println(
            "OK: associação entre empréstimo e material preservada."
        );

        System.out.println(
            "OK: transação encerrada corretamente."
        );
    }

    private static void verificarRegistroBanco(
            ConexaoBanco banco,
            int materialId,
            int emprestimoId
    ) throws Exception {

        String sqlMaterial =
            "SELECT ativo, disponivel "
            + "FROM material WHERE id = " + materialId;

        try (Statement st =
                banco.getConexaoJdbc().createStatement();
             ResultSet rs = st.executeQuery(sqlMaterial)) {

            verificar(rs.next(),
                "O material deveria continuar no banco.");

            verificar(rs.getInt("ativo") == 0,
                "O campo ativo deveria ser 0.");

            verificar(rs.getInt("disponivel") == 0,
                "O campo disponivel deveria ser 0.");
        }

        String sqlEmprestimo =
            "SELECT id FROM emprestimo WHERE id = " + emprestimoId;

        try (Statement st =
                banco.getConexaoJdbc().createStatement();
             ResultSet rs = st.executeQuery(sqlEmprestimo)) {

            verificar(rs.next(),
                "O empréstimo deveria continuar no banco.");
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
