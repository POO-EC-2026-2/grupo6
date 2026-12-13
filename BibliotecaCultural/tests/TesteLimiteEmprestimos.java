
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import exception.RegraNegocioException;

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

public class TesteLimiteEmprestimos {

    private static int contadorISBN = 1;

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-limite-emprestimos-",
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

                EmprestimoService emprestimos = new EmprestimoService(
                    emprestimoRepository,
                    leitorRepository,
                    acervoRepository,
                    reservaRepository,
                    banco.getGerenciadorTransacao()
                );

                testarLimiteCompleto(
                    leitores,
                    acervo,
                    emprestimos
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DO LIMITE DE EMPRESTIMOS PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarLimiteCompleto(
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos
    ) {

        Leitor leitor = leitores.cadastrar(
            "Leitor Limite",
            "limite@theoria.com"
        );

        ItemAcervo primeiroMaterial = novoLivro(acervo);
        ItemAcervo segundoMaterial = novoLivro(acervo);
        ItemAcervo terceiroMaterial = novoLivro(acervo);
        ItemAcervo quartoMaterial = novoLivro(acervo);
        ItemAcervo quintoMaterial = novoLivro(acervo);

        Emprestimo primeiro = emprestimos.realizarEmprestimo(
            leitor.getId(),
            primeiroMaterial.getId(),
            LocalDate.now()
        );

        emprestimos.realizarEmprestimo(
            leitor.getId(),
            segundoMaterial.getId(),
            LocalDate.now()
        );

        emprestimos.realizarEmprestimo(
            leitor.getId(),
            terceiroMaterial.getId(),
            LocalDate.now()
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().size() == 3,
            "O leitor deveria possuir três empréstimos ativos."
        );

        Emprestimo quarto = emprestimos.realizarEmprestimo(
            leitor.getId(),
            quartoMaterial.getId(),
            LocalDate.now()
        );

        verificar(
            quarto != null,
            "O quarto empréstimo deveria ser permitido."
        );

        verificar(
            emprestimos.listarEmprestimosPorLeitor(
                leitor.getId()
            ).size() == 4,
            "O leitor deveria possuir quatro registros de empréstimo."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().size() == 4,
            "O leitor deveria possuir exatamente quatro empréstimos ativos."
        );

        System.out.println(
            "OK: o quarto empréstimo é permitido."
        );

        boolean quintoBloqueado = false;

        try {
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                quintoMaterial.getId(),
                LocalDate.now()
            );

        } catch (RegraNegocioException erro) {
            quintoBloqueado = true;
        }

        verificar(
            quintoBloqueado,
            "O quinto empréstimo simultâneo deveria ser bloqueado."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().size() == 4,
            "A tentativa bloqueada não deveria criar empréstimo."
        );

        verificar(
            acervo.buscarPorId(quintoMaterial.getId())
                .orElseThrow(() ->
                    new AssertionError("Quinto material não encontrado.")
                ).isDisponivel(),
            "O material da tentativa bloqueada deveria continuar disponível."
        );

        System.out.println(
            "OK: o quinto empréstimo é bloqueado."
        );

        emprestimos.registrarDevolucao(
            primeiro.getId(),
            LocalDate.now()
        );

        List<Emprestimo> ativosAposDevolucao =
            emprestimos.listarEmprestimosPorLeitor(
                leitor.getId()
            );

        int quantidadeAtiva = 0;

        for (Emprestimo emprestimo : ativosAposDevolucao) {
            if (emprestimo.getStatus()
                    == model.StatusEmprestimo.ATIVO) {
                quantidadeAtiva++;
            }
        }

        verificar(
            quantidadeAtiva == 3,
            "A devolução deveria liberar uma vaga."
        );

        System.out.println(
            "OK: a devolução libera uma vaga de empréstimo."
        );

        Emprestimo quinto = emprestimos.realizarEmprestimo(
            leitor.getId(),
            quintoMaterial.getId(),
            LocalDate.now()
        );

        verificar(
            quinto != null,
            "O novo empréstimo deveria ser permitido após a devolução."
        );

        verificar(
            emprestimos.listarEmprestimosPorLeitor(
                leitor.getId()
            ).size() == 5,
            "O histórico deveria preservar os cinco empréstimos."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().size() == 4,
            "O leitor deveria voltar a possuir quatro empréstimos ativos."
        );

        System.out.println(
            "OK: novo empréstimo permitido após liberar uma vaga."
        );
    }

    private static ItemAcervo novoLivro(AcervoService acervo) {

        String isbn = String.format(
            "978000000%04d",
            contadorISBN++
        );

        Livro livro = new Livro(
            "Livro de Teste " + contadorISBN,
            "Autor de Teste",
            2020,
            isbn,
            200
        );

        return acervo.cadastrar(livro);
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
