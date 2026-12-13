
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
import model.StatusEmprestimo;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;

public class TesteTransacaoRenovacaoEmprestimo {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-renovacao-",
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

                testarRollbackRenovacao(
                    banco,
                    leitores,
                    acervo,
                    emprestimos
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE TRANSACAO DE RENOVACAO PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackRenovacao(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos
    ) throws Exception {

        Leitor leitor = leitores.cadastrar(
            "Leitor Teste Rollback Renovacao",
            "rollback.renovacao@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Teste Rollback Renovacao",
            "Autor de Teste",
            2020,
            "9780000000777",
            200
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            LocalDate.now()
        );

        LocalDate dataOriginal =
            emprestimo.getDataPrevistaDevolucao();

        verificar(
            emprestimo.getStatus() == StatusEmprestimo.ATIVO,
            "O empréstimo deveria estar ativo."
        );

        verificar(
            emprestimo.getQuantidadeRenovacoes() == 0,
            "O empréstimo deveria começar sem renovações."
        );

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            emprestimos.renovarEmprestimo(
                emprestimo.getId(),
                dataOriginal.plusDays(14)
            );

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha de persistência durante renovação detectada."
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

        verificar(
            emprestimoAtualizado.getStatus()
                == StatusEmprestimo.ATIVO,
            "O status do empréstimo deveria continuar ATIVO."
        );

        verificar(
            emprestimoAtualizado.getDataPrevistaDevolucao()
                .equals(dataOriginal),
            "A data prevista deveria ser restaurada pelo rollback."
        );

        verificar(
            emprestimoAtualizado.getQuantidadeRenovacoes() == 0,
            "A quantidade de renovações deveria continuar em zero."
        );

        System.out.println(
            "OK: status do empréstimo permaneceu ATIVO."
        );

        System.out.println(
            "OK: data prevista original foi preservada."
        );

        System.out.println(
            "OK: contador de renovações permaneceu em zero."
        );

        System.out.println(
            "OK: transação encerrada após rollback."
        );
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_atualizacao_emprestimo_renovacao "
            + "BEFORE UPDATE ON emprestimo "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante renovação do empréstimo'); "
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
                + "falha_atualizacao_emprestimo_renovacao"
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
