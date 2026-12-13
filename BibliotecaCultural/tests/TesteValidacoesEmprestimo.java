
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import exception.RegraNegocioException;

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
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;

public class TesteValidacoesEmprestimo {

    private static LeitorService leitores;
    private static AcervoService acervo;
    private static EmprestimoService emprestimos;
    private static GerenciadorTransacao transacao;

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-validacoes-emprestimo-",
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

                transacao = banco.getGerenciadorTransacao();

                leitores = new LeitorService(
                    leitorRepository,
                    transacao
                );

                acervo = new AcervoService(
                    acervoRepository,
                    transacao
                );

                emprestimos = new EmprestimoService(
                    emprestimoRepository,
                    leitorRepository,
                    acervoRepository,
                    reservaRepository,
                    transacao
                );

                testarIdsInvalidos();
                testarConsultasInvalidas();
                testarDatasNulas();
                testarDevolucaoAnteriorAoEmprestimo();
                testarRenovacaoComDataInvalida();
                testarDevolucaoDuplicada();
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE VALIDACAO DE EMPRESTIMOS PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarIdsInvalidos() {

        verificarIllegalArgument(() ->
            emprestimos.realizarEmprestimo(
                0, 1, LocalDate.now()
            )
        );

        verificarIllegalArgument(() ->
            emprestimos.realizarEmprestimo(
                1, 0, LocalDate.now()
            )
        );

        verificarIllegalArgument(() ->
            emprestimos.registrarDevolucao(
                0, LocalDate.now()
            )
        );

        verificarIllegalArgument(() ->
            emprestimos.renovarEmprestimo(
                0, LocalDate.now().plusDays(30)
            )
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "IDs inválidos não deveriam iniciar transações."
        );

        System.out.println("OK: validação de IDs inválidos.");
    }

    private static void testarConsultasInvalidas() {

        verificarIllegalArgument(() ->
            emprestimos.buscarEmprestimoPorId(0)
        );

        verificarIllegalArgument(() ->
            emprestimos.listarEmprestimosPorLeitor(-1)
        );

        verificarIllegalArgument(() ->
            emprestimos.consultarHistoricoPorLeitor(0)
        );

        verificarIllegalArgument(() ->
            emprestimos.consultarHistoricoPorMaterial(-1)
        );

        verificarIllegalArgument(() ->
            emprestimos.listarEmprestimosAtrasados(null)
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Consultas inválidas não deveriam iniciar transações."
        );

        System.out.println(
            "OK: validação de IDs e datas nas consultas."
        );
    }

    private static void testarDatasNulas() {

        Leitor leitor = novoLeitor("datas-nulas");
        ItemAcervo material = novoLivro();

        verificarIllegalArgument(() ->
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                material.getId(),
                null
            )
        );

        verificarIllegalArgument(() ->
            emprestimos.registrarDevolucao(1, null)
        );

        verificarIllegalArgument(() ->
            emprestimos.renovarEmprestimo(1, null)
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().isEmpty(),
            "Datas nulas não devem gerar empréstimos."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Datas nulas não deveriam iniciar transações."
        );

        System.out.println("OK: rejeição de datas nulas.");
    }

    private static void testarDevolucaoAnteriorAoEmprestimo() {

        Leitor leitor = novoLeitor("devolucao-invalida");
        ItemAcervo material = novoLivro();

        LocalDate dataEmprestimo = LocalDate.now();

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            dataEmprestimo
        );

        boolean bloqueado = false;

        try {
            emprestimos.registrarDevolucao(
                emprestimo.getId(),
                dataEmprestimo.minusDays(1)
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "A devolução anterior ao empréstimo deve ser bloqueada."
        );

        Emprestimo persistido = emprestimos.buscarEmprestimoPorId(
            emprestimo.getId()
        ).orElseThrow(() ->
            new AssertionError("Empréstimo não encontrado.")
        );

        verificar(
            persistido.getStatus() == StatusEmprestimo.ATIVO,
            "A tentativa inválida não deve alterar o status."
        );

        verificar(
            persistido.getDataDevolucao() == null,
            "A tentativa inválida não deve registrar devolução."
        );

        System.out.println(
            "OK: bloqueio de devolução anterior ao empréstimo."
        );
    }

    private static void testarRenovacaoComDataInvalida() {

        Leitor leitor = novoLeitor("renovacao-invalida");
        ItemAcervo material = novoLivro();

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            LocalDate.now()
        );

        boolean bloqueado = false;

        try {
            emprestimos.renovarEmprestimo(
                emprestimo.getId(),
                emprestimo.getDataPrevistaDevolucao()
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "A nova data deve ser posterior à data prevista atual."
        );

        Emprestimo persistido = emprestimos.buscarEmprestimoPorId(
            emprestimo.getId()
        ).orElseThrow(() ->
            new AssertionError("Empréstimo não encontrado.")
        );

        verificar(
            persistido.getQuantidadeRenovacoes() == 0,
            "A renovação inválida não deve alterar o contador."
        );

        System.out.println(
            "OK: bloqueio de renovação com data inválida."
        );
    }

    private static void testarDevolucaoDuplicada() {

        Leitor leitor = novoLeitor("devolucao-duplicada");
        ItemAcervo material = novoLivro();

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            LocalDate.now()
        );

        emprestimos.registrarDevolucao(
            emprestimo.getId(),
            LocalDate.now()
        );

        boolean bloqueado = false;

        try {
            emprestimos.registrarDevolucao(
                emprestimo.getId(),
                LocalDate.now()
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "Um empréstimo já devolvido não pode ser devolvido novamente."
        );

        System.out.println(
            "OK: bloqueio de devolução duplicada."
        );
    }

    private static Leitor novoLeitor(String identificador) {

        return leitores.cadastrar(
            "Leitor " + identificador,
            identificador + "@theoria.com"
        );
    }

    private static ItemAcervo novoLivro() {

        int numero = (int) (System.nanoTime() % 100000);

        Livro livro = new Livro(
            "Livro de Teste " + numero,
            "Autor de Teste",
            2020,
            String.format("978%010d", numero),
            200
        );

        return acervo.cadastrar(livro);
    }

    private static void verificarIllegalArgument(
            Runnable operacao
    ) {

        boolean bloqueado = false;

        try {
            operacao.run();

        } catch (IllegalArgumentException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "Era esperada uma IllegalArgumentException."
        );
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
