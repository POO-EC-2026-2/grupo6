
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
import service.reserva.ReservaService;

/**
 * Testa o rollback de uma devolução de empréstimo
 * quando ocorre uma falha durante a atualização do material.
 */
public class TesteTransacaoEmprestimo {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-emprestimo-",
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

                // Inicializa também o serviço de reservas
                // utilizado pela estrutura de circulação.
                new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    banco.getGerenciadorTransacao()
                );

                testarRollbackDevolucao(
                    banco,
                    leitores,
                    acervo,
                    emprestimos
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE TRANSACAO DE EMPRESTIMO PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackDevolucao(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos
    ) throws Exception {

        Leitor leitor = leitores.cadastrar(
            "Leitor Teste Rollback",
            "rollback.emprestimo@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Teste Rollback Emprestimo",
            "Autor de Teste",
            2020,
            "9780000000888",
            200
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            LocalDate.now()
        );

        verificar(
            emprestimo.getStatus() == StatusEmprestimo.ATIVO,
            "O empréstimo deveria começar ativo."
        );

        ItemAcervo materialInicial = acervo.buscarPorId(
            material.getId()
        ).orElseThrow(() ->
            new AssertionError("Material não encontrado.")
        );

        verificar(
            !materialInicial.isDisponivel(),
            "O material deveria estar indisponível após o empréstimo."
        );

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            emprestimos.registrarDevolucao(
                emprestimo.getId(),
                LocalDate.now()
            );

        } catch (RepositorioException erro) {
            falhaDetectada = true;

            System.out.println(
                "OK: falha de persistência durante devolução detectada."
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
            "O status do empréstimo deveria voltar para ATIVO."
        );

        verificar(
            emprestimoAtualizado.getDataDevolucao() == null,
            "A data de devolução deveria continuar nula."
        );

        ItemAcervo materialAtualizado = acervo.buscarPorId(
            material.getId()
        ).orElseThrow(() ->
            new AssertionError("Material não encontrado.")
        );

        verificar(
            !materialAtualizado.isDisponivel(),
            "O material deveria continuar indisponível."
        );

        System.out.println(
            "OK: status do empréstimo restaurado para ATIVO."
        );

        System.out.println(
            "OK: data de devolução permaneceu nula."
        );

        System.out.println(
            "OK: disponibilidade do material foi preservada."
        );

        System.out.println(
            "OK: transação encerrada após rollback."
        );
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_atualizacao_material_devolucao "
            + "BEFORE UPDATE ON material "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante devolução do empréstimo'); "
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
                + "falha_atualizacao_material_devolucao"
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
