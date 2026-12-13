
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import model.Emprestimo;
import model.Leitor;
import model.Livro;
import model.Reserva;
import model.StatusEmprestimo;
import model.StatusReserva;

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

public class TesteInativacaoPreservaHistoricoLeitor {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-historico-leitor-",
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

                testarPreservacaoHistorico(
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
            "TODOS OS TESTES DE PRESERVACAO DO HISTORICO DO LEITOR PASSARAM!"
        );
    }

    private static void testarPreservacaoHistorico(
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos,
            ReservaService reservas,
            GerenciadorTransacao transacao
    ) {

        LocalDate hoje = LocalDate.of(2026, 12, 11);

        Leitor leitor = leitores.cadastrar(
            "Leitor com Historico",
            "historico@theoria.com"
        );

        Livro livroEmprestimo = (Livro) acervo.cadastrar(
            new Livro(
                "Livro Emprestado",
                "Autor do Livro",
                2020,
                "ISBN-HIST-001",
                200
            )
        );

        Livro livroReserva = (Livro) acervo.cadastrar(
            new Livro(
                "Livro Reservado",
                "Autor da Reserva",
                2021,
                "ISBN-HIST-002",
                250
            )
        );

        Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            leitor.getId(),
            livroEmprestimo.getId(),
            hoje
        );

        Reserva reserva = reservas.realizarReserva(
            leitor.getId(),
            livroReserva.getId(),
            hoje
        );

        verificar(
            emprestimo.getStatus() == StatusEmprestimo.ATIVO,
            "O empréstimo deveria estar ativo antes da inativação."
        );

        verificar(
            reserva.getStatus() == StatusReserva.DISPONIVEL,
            "A reserva deveria estar disponível antes da inativação."
        );

        verificar(
            emprestimos.consultarHistoricoPorLeitor(
                leitor.getId()
            ).size() == 1,
            "Deveria existir um empréstimo no histórico."
        );

        verificar(
            reservas.listarReservasPorLeitor(
                leitor.getId()
            ).size() == 1,
            "Deveria existir uma reserva no histórico."
        );

        boolean resultado = leitores.inativar(leitor.getId());

        verificar(
            resultado,
            "A inativação do leitor deveria ser concluída."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "A transação deveria estar encerrada."
        );

        List<Emprestimo> historicoEmprestimos =
            emprestimos.consultarHistoricoPorLeitor(
                leitor.getId()
            );

        List<Reserva> historicoReservas =
            reservas.listarReservasPorLeitor(
                leitor.getId()
            );

        verificar(
            historicoEmprestimos.size() == 1,
            "O empréstimo deveria permanecer no histórico."
        );

        verificar(
            historicoReservas.size() == 1,
            "A reserva deveria permanecer no histórico."
        );

        Emprestimo emprestimoPersistido =
            historicoEmprestimos.get(0);

        Reserva reservaPersistida =
            historicoReservas.get(0);

        verificar(
            emprestimoPersistido.getId() == emprestimo.getId(),
            "O ID do empréstimo deveria ser preservado."
        );

        verificar(
            emprestimoPersistido.getStatus()
                == StatusEmprestimo.ATIVO,
            "O status do empréstimo não deveria ser alterado."
        );

        verificar(
            reservaPersistida.getId() == reserva.getId(),
            "O ID da reserva deveria ser preservado."
        );

        verificar(
            reservaPersistida.getStatus()
                == StatusReserva.DISPONIVEL,
            "O status da reserva não deveria ser alterado."
        );

        verificar(
            emprestimoPersistido.getLeitor().getId()
                == leitor.getId(),
            "O empréstimo deveria continuar associado ao leitor."
        );

        verificar(
            reservaPersistida.getLeitor().getId()
                == leitor.getId(),
            "A reserva deveria continuar associada ao leitor."
        );

        verificar(
            !emprestimoPersistido.getLeitor().isAtivo(),
            "O empréstimo deveria apontar para o leitor inativo."
        );

        verificar(
            !reservaPersistida.getLeitor().isAtivo(),
            "A reserva deveria apontar para o leitor inativo."
        );

        System.out.println(
            "OK: histórico de empréstimos preservado."
        );

        System.out.println(
            "OK: histórico de reservas preservado."
        );

        System.out.println(
            "OK: associações com o leitor preservadas."
        );

        System.out.println(
            "OK: estados originais de empréstimo e reserva preservados."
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
