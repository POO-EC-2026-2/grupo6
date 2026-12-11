
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import exception.RegraNegocioException;

import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Livro;
import model.Reserva;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;
import service.reserva.ReservaService;

public class TesteEmprestimoService {

    private static LeitorService leitores;
    private static AcervoService acervo;
    private static EmprestimoService emprestimos;
    private static ReservaService reservas;

    private static int contadorISBN = 1;

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-emprestimo-service-",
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

                reservas = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    banco.getGerenciadorTransacao()
                );

                testarLimiteEmprestimos();
                testarRenovacoes();
                testarBloqueioEmprestimoAtrasado();
                testarBloqueioReservaDeOutroLeitor();
                testarBloqueioEmprestimoDevolvido();
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DO EMPRESTIMOSERVICE PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarLimiteEmprestimos() {

        Leitor leitor = novoLeitor("limite");

        Emprestimo[] cadastrados = new Emprestimo[4];

        for (int i = 0; i < 4; i++) {

            ItemAcervo material = novoLivro();

            cadastrados[i] = emprestimos.realizarEmprestimo(
                leitor.getId(),
                material.getId(),
                LocalDate.now()
            );
        }

        verificar(
            emprestimos.listarEmprestimosPorLeitor(
                leitor.getId()
            ).size() == 4,
            "O leitor deve possuir quatro empréstimos."
        );

        ItemAcervo quintoMaterial = novoLivro();

        boolean bloqueado = false;

        try {
            emprestimos.realizarEmprestimo(
                leitor.getId(),
                quintoMaterial.getId(),
                LocalDate.now()
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "O quinto empréstimo simultâneo deve ser bloqueado."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().size() == 4,
            "O empréstimo bloqueado não deve ser persistido."
        );

        System.out.println("OK: limite de quatro empréstimos.");
    }

    private static void testarRenovacoes() {

        Leitor leitor = novoLeitor("renovacao");
        ItemAcervo material = novoLivro();

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            LocalDate.now()
        );

        LocalDate primeiraData =
            emprestimo.getDataPrevistaDevolucao().plusDays(14);

        Emprestimo primeiraRenovacao =
            emprestimos.renovarEmprestimo(
                emprestimo.getId(),
                primeiraData
            );

        verificar(
            primeiraRenovacao.getQuantidadeRenovacoes() == 1,
            "A primeira renovação deve ser contabilizada."
        );

        LocalDate segundaData =
            primeiraRenovacao.getDataPrevistaDevolucao().plusDays(14);

        Emprestimo segundaRenovacao =
            emprestimos.renovarEmprestimo(
                emprestimo.getId(),
                segundaData
            );

        verificar(
            segundaRenovacao.getQuantidadeRenovacoes() == 2,
            "A segunda renovação deve ser contabilizada."
        );

        boolean terceiraBloqueada = false;

        try {
            emprestimos.renovarEmprestimo(
                emprestimo.getId(),
                segundaData.plusDays(14)
            );

        } catch (RegraNegocioException erro) {
            terceiraBloqueada = true;
        }

        verificar(
            terceiraBloqueada,
            "A terceira renovação deve ser bloqueada."
        );

        Emprestimo persistido = emprestimos.buscarEmprestimoPorId(
            emprestimo.getId()
        ).orElseThrow(() ->
            new AssertionError("Empréstimo não encontrado.")
        );

        verificar(
            persistido.getQuantidadeRenovacoes() == 2,
            "A tentativa bloqueada não deve alterar as renovações."
        );

        System.out.println("OK: limite de duas renovações.");
    }

    private static void testarBloqueioEmprestimoAtrasado() {

        Leitor leitor = novoLeitor("atrasado");
        ItemAcervo material = novoLivro();

        LocalDate dataAntiga = LocalDate.now().minusDays(30);

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitor.getId(),
            material.getId(),
            dataAntiga
        );

        verificar(
            emprestimo.isAtrasado(LocalDate.now()),
            "O empréstimo de teste deveria estar atrasado."
        );

        boolean bloqueado = false;

        try {
            emprestimos.renovarEmprestimo(
                emprestimo.getId(),
                LocalDate.now().plusDays(30)
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "Empréstimos atrasados não podem ser renovados."
        );

        System.out.println("OK: bloqueio de empréstimo atrasado.");
    }

    private static void testarBloqueioReservaDeOutroLeitor() {

        Leitor titular = novoLeitor("titular-reserva");
        Leitor outroLeitor = novoLeitor("outro-reserva");

        ItemAcervo material = novoLivro();

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            titular.getId(),
            material.getId(),
            LocalDate.now()
        );

        Reserva reserva = reservas.realizarReserva(
            outroLeitor.getId(),
            material.getId(),
            LocalDate.now()
        );

        verificar(
            reserva != null,
            "A reserva do outro leitor deveria ser criada."
        );

        boolean bloqueado = false;

        try {
            emprestimos.renovarEmprestimo(
                emprestimo.getId(),
                emprestimo.getDataPrevistaDevolucao().plusDays(14)
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "Reserva válida de outro leitor deve bloquear renovação."
        );

        Emprestimo persistido = emprestimos.buscarEmprestimoPorId(
            emprestimo.getId()
        ).orElseThrow(() ->
            new AssertionError("Empréstimo não encontrado.")
        );

        verificar(
            persistido.getQuantidadeRenovacoes() == 0,
            "A renovação bloqueada não deve alterar o contador."
        );

        System.out.println(
            "OK: bloqueio por reserva de outro leitor."
        );
    }

    private static void testarBloqueioEmprestimoDevolvido() {

        Leitor leitor = novoLeitor("devolvido");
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
            emprestimos.renovarEmprestimo(
                emprestimo.getId(),
                LocalDate.now().plusDays(30)
            );

        } catch (RegraNegocioException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "Empréstimos devolvidos não podem ser renovados."
        );

        System.out.println(
            "OK: bloqueio de renovação após devolução."
        );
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
