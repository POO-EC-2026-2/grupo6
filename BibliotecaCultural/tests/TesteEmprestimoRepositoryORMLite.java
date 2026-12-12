
package tests;

import exception.RepositorioException;
import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Livro;
import model.StatusEmprestimo;

import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Testa a integração do EmprestimoRepositoryORMLite
 * com SQLite e ORMLite.
 */
public class TesteEmprestimoRepositoryORMLite {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-emprestimo-teste-",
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

                Leitor leitor1 = executarTransacao(
                    transacao,
                    () -> leitorRepository.salvar(
                        new Leitor(
                            "Ana Silva",
                            "ana.emprestimo@email.com"
                        )
                    )
                );

                Leitor leitor2 = executarTransacao(
                    transacao,
                    () -> leitorRepository.salvar(
                        new Leitor(
                            "Carlos Souza",
                            "carlos.emprestimo@email.com"
                        )
                    )
                );

                ItemAcervo livro1 = executarTransacao(
                    transacao,
                    () -> acervoRepository.salvar(
                        new Livro(
                            "Clean Code",
                            "Robert C. Martin",
                            2008,
                            "9780132350884",
                            464
                        )
                    )
                );

                ItemAcervo livro2 = executarTransacao(
                    transacao,
                    () -> acervoRepository.salvar(
                        new Livro(
                            "Effective Java",
                            "Joshua Bloch",
                            2018,
                            "9780134685991",
                            416
                        )
                    )
                );

                testarCadastro(
                    emprestimoRepository,
                    transacao,
                    leitor1,
                    leitor2,
                    livro1,
                    livro2
                );

                testarConsultas(
                    emprestimoRepository,
                    leitor1,
                    livro1
                );

                testarAtualizacao(
                    emprestimoRepository,
                    transacao
                );

                testarProtecaoHistorico(
                    emprestimoRepository
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE EMPRESTIMOS FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarCadastro(
            EmprestimoRepositoryORMLite repositorio,
            GerenciadorTransacao transacao,
            Leitor leitor1,
            Leitor leitor2,
            ItemAcervo livro1,
            ItemAcervo livro2
    ) throws Exception {

        LocalDate hoje = LocalDate.now();

        Emprestimo primeiro = executarTransacao(
            transacao,
            () -> repositorio.salvar(
                new Emprestimo(
                    leitor1,
                    livro1,
                    hoje.minusDays(20),
                    hoje.minusDays(6)
                )
            )
        );

        Emprestimo segundo = executarTransacao(
            transacao,
            () -> repositorio.salvar(
                new Emprestimo(
                    leitor1,
                    livro2,
                    hoje,
                    hoje.plusDays(14)
                )
            )
        );

        Emprestimo terceiro = executarTransacao(
            transacao,
            () -> repositorio.salvar(
                new Emprestimo(
                    leitor2,
                    livro1,
                    hoje.minusDays(30),
                    hoje.minusDays(16)
                )
            )
        );

        verificar(
            primeiro.getId() > 0
                && segundo.getId() > 0
                && terceiro.getId() > 0,
            "Os IDs dos empréstimos devem ser gerados pelo banco."
        );

        verificar(
            primeiro.getId() != segundo.getId()
                && primeiro.getId() != terceiro.getId()
                && segundo.getId() != terceiro.getId(),
            "Os empréstimos devem possuir IDs diferentes."
        );

        verificar(
            primeiro.getStatus() == StatusEmprestimo.ATIVO,
            "O novo empréstimo deveria estar ativo."
        );

        verificar(
            primeiro.getLeitor().getId() == leitor1.getId(),
            "O leitor associado não foi preservado."
        );

        verificar(
            primeiro.getMaterial().getId() == livro1.getId(),
            "O material associado não foi preservado."
        );

        // O terceiro empréstimo será devolvido para testar
        // a separação entre registros ativos e históricos.
        terceiro.setStatus(StatusEmprestimo.DEVOLVIDO);
        terceiro.setDataDevolucao(hoje);

        verificar(
            executarTransacao(
                transacao,
                () -> repositorio.atualizar(terceiro)
            ),
            "O terceiro empréstimo deveria ser atualizado."
        );

        System.out.println(
            "OK: cadastro, IDs automáticos e associações."
        );
    }

    private static void testarConsultas(
            EmprestimoRepositoryORMLite repositorio,
            Leitor leitor,
            ItemAcervo livro
    ) {

        List<Emprestimo> todos = repositorio.listarTodos();

        verificar(
            todos.size() == 3,
            "Deveriam existir três registros de empréstimo."
        );

        List<Emprestimo> porLeitor =
            repositorio.listarPorLeitor(leitor.getId());

        verificar(
            porLeitor.size() == 2,
            "O leitor deveria possuir dois empréstimos."
        );

        List<Emprestimo> porMaterial =
            repositorio.listarPorMaterial(livro.getId());

        verificar(
            porMaterial.size() == 2,
            "O material deveria possuir dois registros de empréstimo."
        );

        List<Emprestimo> ativos = repositorio.listarAtivos();

        verificar(
            ativos.size() == 2,
            "Deveriam existir dois empréstimos ativos."
        );

        List<Emprestimo> atrasados =
            repositorio.listarAtrasados(LocalDate.now());

        verificar(
            atrasados.size() == 1,
            "Deveria existir um empréstimo atrasado."
        );

        verificar(
            repositorio.contarAtivosPorLeitor(leitor.getId()) == 2,
            "A contagem de empréstimos ativos do leitor está incorreta."
        );

        verificar(
            repositorio.existeEmprestimoAtivo(livro.getId()),
            "Deveria existir empréstimo ativo para o material."
        );

        Optional<Emprestimo> encontrado =
            repositorio.buscarPorId(ativos.get(0).getId());

        verificar(
            encontrado.isPresent(),
            "O empréstimo deveria ser encontrado pelo ID."
        );

        verificar(
            !repositorio.buscarPorId(999999).isPresent(),
            "Um ID inexistente não deveria retornar empréstimo."
        );

        System.out.println(
            "OK: consultas, filtros, atrasos e contagens."
        );
    }

    private static void testarAtualizacao(
            EmprestimoRepositoryORMLite repositorio,
            GerenciadorTransacao transacao
    ) throws Exception {

        Emprestimo emprestimo = repositorio.listarAtrasados(
            LocalDate.now()
        ).get(0);

        LocalDate hoje = LocalDate.now();

        emprestimo.setDataPrevistaDevolucao(
            hoje.plusDays(1)
        );

        boolean atualizado = executarTransacao(
            transacao,
            () -> repositorio.atualizar(emprestimo)
        );

        verificar(
            atualizado,
            "A atualização do empréstimo deveria funcionar."
        );

        Emprestimo recuperado =
            repositorio.buscarPorId(emprestimo.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "Empréstimo atualizado não encontrado."
                    )
                );

        verificar(
            recuperado.getDataPrevistaDevolucao().equals(
                hoje.plusDays(1)
            ),
            "A nova data prevista não foi persistida."
        );

        verificar(
            repositorio.listarAtrasados(hoje).isEmpty(),
            "Não deveria restar empréstimo atrasado."
        );

        System.out.println(
            "OK: atualização e persistência das datas."
        );
    }

    private static void testarProtecaoHistorico(
            EmprestimoRepositoryORMLite repositorio
    ) {

        boolean exclusaoBloqueada = false;

        try {
            repositorio.removerPorId(1);

        } catch (UnsupportedOperationException erro) {
            exclusaoBloqueada = true;
        }

        verificar(
            exclusaoBloqueada,
            "A exclusão física do histórico deveria ser bloqueada."
        );

        verificar(
            repositorio.listarTodos().size() == 3,
            "Os registros históricos deveriam continuar preservados."
        );

        System.out.println(
            "OK: proteção contra exclusão física do histórico."
        );
    }

    private static <T> T executarTransacao(
            GerenciadorTransacao transacao,
            Operacao<T> operacao
    ) throws Exception {

        try {
            transacao.iniciar();

            T resultado = operacao.executar();

            transacao.confirmar();

            return resultado;

        } catch (Exception erro) {

            if (transacao.isTransacaoAtiva()) {
                try {
                    transacao.rollback();
                } catch (Exception erroRollback) {
                    erro.addSuppressed(erroRollback);
                }
            }

            throw erro;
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

    private interface Operacao<T> {
        T executar() throws Exception;
    }
}
