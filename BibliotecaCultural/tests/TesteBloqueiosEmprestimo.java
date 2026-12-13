
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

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

public class TesteBloqueiosEmprestimo {

    private static LeitorService leitores;
    private static AcervoService acervo;
    private static EmprestimoService emprestimos;

    private static int contadorISBN = 1;

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-bloqueios-emprestimo-",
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

                leitores = new LeitorService(
                    leitorRepository,
                    banco.getGerenciadorTransacao()
                );

                acervo = new AcervoService(
                    acervoRepository,
                    banco.getGerenciadorTransacao()
                );

                emprestimos = new EmprestimoService(
                    emprestimoRepository,
                    leitorRepository,
                    acervoRepository,
                    reservaRepository,
                    banco.getGerenciadorTransacao()
                );

                testarLeitorInativo();
                testarMaterialInativo();
                testarMaterialJaEmprestado();
                testarEntidadesInexistentes();
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE BLOQUEIO DE EMPRESTIMOS PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarLeitorInativo() {

        Leitor leitor = novoLeitor("inativo");

        ItemAcervo material = novoLivro();

        verificar(
            leitores.inativar(leitor.getId()),
            "O leitor deveria ser inativado."
        );

        boolean bloqueado = false;

        try {
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                material.getId(),
                LocalDate.now()
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "Leitores inativos não podem realizar empréstimos."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().isEmpty(),
            "O empréstimo de leitor inativo não deveria ser registrado."
        );

        System.out.println("OK: bloqueio de leitor inativo.");
    }

    private static void testarMaterialInativo() {

        Leitor leitor = novoLeitor("material-inativo");

        ItemAcervo material = novoLivro();

        verificar(
            acervo.inativar(material.getId()),
            "O material deveria ser inativado."
        );

        boolean bloqueado = false;

        try {
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                material.getId(),
                LocalDate.now()
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "Materiais inativos não podem ser emprestados."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().isEmpty(),
            "O empréstimo de material inativo não deveria ser registrado."
        );

        System.out.println("OK: bloqueio de material inativo.");
    }

    private static void testarMaterialJaEmprestado() {

        Leitor primeiro = novoLeitor("primeiro");
        Leitor segundo = novoLeitor("segundo");

        ItemAcervo material = novoLivro();

        Emprestimo primeiroEmprestimo =
            emprestimos.realizarEmprestimo(
                primeiro.getId(),
                material.getId(),
                LocalDate.now()
            );

        verificar(
            primeiroEmprestimo != null,
            "O primeiro empréstimo deveria ser realizado."
        );

        boolean bloqueado = false;

        try {
            emprestimos.realizarEmprestimo(
                segundo.getId(),
                material.getId(),
                LocalDate.now()
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "Um material já emprestado não pode ser emprestado novamente."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().size() == 1,
            "A segunda tentativa não deveria criar outro empréstimo."
        );

        System.out.println("OK: bloqueio de material já emprestado.");
    }

    private static void testarEntidadesInexistentes() {

        int ativosAntes = emprestimos.listarEmprestimosAtivos().size();
        Leitor leitor = novoLeitor("inexistente");

        ItemAcervo material = novoLivro();

        boolean leitorInexistenteBloqueado = false;

        try {
            emprestimos.realizarEmprestimo(
                999999,
                material.getId(),
                LocalDate.now()
            );

        } catch (RegraNegocioException erro) {
            leitorInexistenteBloqueado = true;
        }

        verificar(
            leitorInexistenteBloqueado,
            "Um leitor inexistente deve ser bloqueado."
        );

        boolean materialInexistenteBloqueado = false;

        try {
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                999999,
                LocalDate.now()
            );

        } catch (RegraNegocioException erro) {
            materialInexistenteBloqueado = true;
        }

        verificar(
            materialInexistenteBloqueado,
            "Um material inexistente deve ser bloqueado."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().size() == ativosAntes,
            "Entidades inexistentes não devem gerar empréstimos."
        );

        System.out.println("OK: bloqueio de entidades inexistentes.");
    }

    private static Leitor novoLeitor(String identificador) {

        return leitores.cadastrar(
            "Leitor " + identificador,
            identificador + "@theoria.com"
        );
    }

    private static ItemAcervo novoLivro() {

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
