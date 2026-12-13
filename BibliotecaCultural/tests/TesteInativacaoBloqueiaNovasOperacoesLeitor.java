
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import exception.RegraNegocioException;

import model.Leitor;
import model.Livro;

import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;
import service.reserva.ReservaService;

public class TesteInativacaoBloqueiaNovasOperacoesLeitor {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-bloqueio-leitor-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                GerenciadorTransacao transacao =
                    banco.getGerenciadorTransacao();

                LeitorRepositoryORMLite leitorRepositorio =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoRepositoryORMLite acervoRepositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                EmprestimoRepositoryORMLite emprestimoRepositorio =
                    new EmprestimoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                ReservaRepositoryORMLite reservaRepositorio =
                    new ReservaRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                LeitorService leitores = new LeitorService(
                    leitorRepositorio,
                    transacao
                );

                AcervoService acervo = new AcervoService(
                    acervoRepositorio,
                    transacao
                );

                EmprestimoService emprestimos =
                    new EmprestimoService(
                        emprestimoRepositorio,
                        leitorRepositorio,
                        acervoRepositorio,
                        reservaRepositorio,
                        transacao
                    );

                ReservaService reservas = new ReservaService(
                    reservaRepositorio,
                    leitorRepositorio,
                    acervoRepositorio,
                    emprestimoRepositorio,
                    transacao
                );

                testarBloqueios(
                    leitores,
                    acervo,
                    emprestimos,
                    reservas,
                    transacao
                );
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE BLOQUEIO DO LEITOR INATIVO PASSARAM!"
        );
    }

    private static void testarBloqueios(
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos,
            ReservaService reservas,
            GerenciadorTransacao transacao
    ) {

        LocalDate hoje = LocalDate.of(2026, 12, 11);

        Leitor leitor = leitores.cadastrar(
            "Leitor Inativo",
            "bloqueio@theoria.com"
        );

        Livro livroEmprestimo = (Livro) acervo.cadastrar(
            new Livro(
                "Livro para Emprestimo",
                "Autor Um",
                2020,
                "ISBN-BLOQ-001",
                200
            )
        );

        Livro livroReserva = (Livro) acervo.cadastrar(
            new Livro(
                "Livro para Reserva",
                "Autor Dois",
                2021,
                "ISBN-BLOQ-002",
                250
            )
        );

        verificar(
            leitores.inativar(leitor.getId()),
            "O leitor deveria ser inativado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação de inativação deveria estar encerrada."
        );

        esperarRegraNegocio(
            () -> emprestimos.realizarEmprestimo(
                leitor.getId(),
                livroEmprestimo.getId(),
                hoje
            ),
            "O empréstimo deveria ser bloqueado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação do empréstimo recusado deveria ser encerrada."
        );

        verificar(
            emprestimos.consultarHistoricoPorLeitor(
                leitor.getId()
            ).isEmpty(),
            "Não deveria existir empréstimo após a tentativa recusada."
        );

        verificar(
            acervo.buscarPorId(livroEmprestimo.getId())
                .orElseThrow(() ->
                    new AssertionError("Livro não encontrado.")
                )
                .isDisponivel(),
            "O livro deveria continuar disponível."
        );

        System.out.println(
            "OK: empréstimo bloqueado para leitor inativo."
        );

        esperarRegraNegocio(
            () -> reservas.realizarReserva(
                leitor.getId(),
                livroReserva.getId(),
                hoje
            ),
            "A reserva deveria ser bloqueada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação da reserva recusada deveria ser encerrada."
        );

        verificar(
            reservas.listarReservasPorLeitor(
                leitor.getId()
            ).isEmpty(),
            "Não deveria existir reserva após a tentativa recusada."
        );

        verificar(
            acervo.buscarPorId(livroReserva.getId())
                .orElseThrow(() ->
                    new AssertionError("Livro não encontrado.")
                )
                .isDisponivel(),
            "O livro deveria continuar disponível."
        );

        System.out.println(
            "OK: reserva bloqueada para leitor inativo."
        );

        verificar(
            !leitores.buscarPorId(leitor.getId())
                .orElseThrow(() ->
                    new AssertionError("Leitor não encontrado.")
                )
                .isAtivo(),
            "O leitor deveria continuar inativo."
        );

        verificar(
            leitores.listarTodos().size() == 1,
            "O registro do leitor deveria continuar preservado."
        );

        System.out.println(
            "OK: tentativas recusadas não criaram registros."
        );

        System.out.println(
            "OK: materiais permaneceram disponíveis."
        );

        System.out.println(
            "OK: leitor permaneceu inativo e cadastrado."
        );
    }

    private static void esperarRegraNegocio(
            Runnable operacao,
            String mensagem
    ) {

        try {
            operacao.run();

        } catch (RegraNegocioException erro) {
            return;
        }

        throw new AssertionError(mensagem);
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
