
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import exception.RepositorioException;

import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Livro;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;

/**
 * Testa o rollback do cadastro de empréstimo
 * quando ocorre uma falha ao atualizar a disponibilidade
 * do material após a inserção do empréstimo.
 */
public class TesteTransacaoCadastroEmprestimo {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-cadastro-emprestimo-",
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

                testarRollbackCadastro(
                    banco,
                    leitores,
                    acervo,
                    emprestimos
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE ROLLBACK DO CADASTRO "
                + "DE EMPRESTIMO PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackCadastro(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos
    ) throws Exception {

        Leitor leitor = leitores.cadastrar(
            "Leitor Rollback Cadastro Emprestimo",
            "rollback.cadastro.emprestimo@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Rollback Cadastro Emprestimo",
            "Autor de Teste",
            2020,
            "9780000000555",
            200
        );

        ItemAcervo material = acervo.cadastrar(livro);

        verificar(
            material.isDisponivel(),
            "O material deveria começar disponível."
        );

        verificar(
            emprestimos.consultarHistoricoPorMaterial(
                material.getId()
            ).isEmpty(),
            "Não deveria existir histórico inicial de empréstimos."
        );

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                material.getId(),
                LocalDate.now()
            );

        } catch (RepositorioException erro) {

            falhaDetectada = true;

            System.out.println(
                "OK: falha durante atualização do material detectada."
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

        List<Emprestimo> historico =
            emprestimos.consultarHistoricoPorMaterial(
                material.getId()
            );

        verificar(
            historico.isEmpty(),
            "O empréstimo inserido deveria ter sido desfeito pelo rollback."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().isEmpty(),
            "Não deveria existir empréstimo ativo após o rollback."
        );

        ItemAcervo materialAtualizado = acervo.buscarPorId(
            material.getId()
        ).orElseThrow(() ->
            new AssertionError("Material não encontrado.")
        );

        verificar(
            materialAtualizado.isDisponivel(),
            "A disponibilidade do material deveria ser restaurada."
        );

        verificar(
            materialAtualizado.isAtivo(),
            "O material deveria continuar ativo."
        );

        System.out.println(
            "OK: inserção do empréstimo desfeita."
        );

        System.out.println(
            "OK: histórico permaneceu vazio."
        );

        System.out.println(
            "OK: nenhum empréstimo ativo foi criado."
        );

        System.out.println(
            "OK: disponibilidade do material foi preservada."
        );

        System.out.println(
            "OK: material permaneceu ativo."
        );

        System.out.println(
            "OK: transação encerrada após rollback."
        );
    }

    private static void criarFalhaSimulada(
            ConexaoBanco banco
    ) throws Exception {

        String sql =
            "CREATE TRIGGER falha_cadastro_emprestimo_material "
            + "BEFORE UPDATE ON material "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante cadastro de emprestimo'); "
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
                + "falha_cadastro_emprestimo_material"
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
