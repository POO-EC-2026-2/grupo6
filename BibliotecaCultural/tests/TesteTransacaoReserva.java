
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import exception.RepositorioException;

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
import service.leitor.LeitorService;
import service.reserva.ReservaService;

/**
 * Testa o rollback de uma operação de reserva
 * quando ocorre uma falha durante a atualização da fila.
 */
public class TesteTransacaoReserva {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-transacao-reserva-",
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

                ReservaService reservas = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    banco.getGerenciadorTransacao()
                );

                testarRollbackCadastroReserva(
                    banco,
                    leitores,
                    acervo,
                    reservas
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE TRANSACAO DE RESERVA PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarRollbackCadastroReserva(
            ConexaoBanco banco,
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) throws Exception {

        Leitor leitor = leitores.cadastrar(
            "Leitor Teste Rollback",
            "rollback.reserva@theoria.com"
        );

        Livro livro = new Livro(
            "Livro Teste Rollback",
            "Autor de Teste",
            2020,
            "9780000000999",
            200
        );

        ItemAcervo material = acervo.cadastrar(livro);

        verificar(
            material.isDisponivel(),
            "O material deveria começar disponível."
        );

        criarFalhaSimulada(banco);

        boolean falhaDetectada = false;

        try {
            reservas.realizarReserva(
                leitor.getId(),
                material.getId(),
                LocalDate.now()
            );

        } catch (RepositorioException erro) {
            falhaDetectada = true;

            System.out.println(
                "OK: falha de persistência detectada."
            );
        }

        removerFalhaSimulada(banco);

        verificar(
            falhaDetectada,
            "A falha simulada deveria ter sido detectada."
        );

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação deveria estar encerrada após o rollback."
        );

        List<Reserva> historico =
            reservas.listarReservasPorMaterial(
                material.getId()
            );

        verificar(
            historico.isEmpty(),
            "A reserva inserida deveria ter sido desfeita pelo rollback."
        );

        verificar(
            reservas.consultarFila(
                material.getId()
            ).isEmpty(),
            "A fila não deveria conter reservas após o rollback."
        );

        verificar(
            !reservas.consultarProximaReserva(
                material.getId()
            ).isPresent(),
            "Não deveria existir próxima reserva após o rollback."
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

        System.out.println(
            "OK: inserção e atualização da reserva desfeitas."
        );

        System.out.println(
            "OK: fila permaneceu consistente."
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
            "CREATE TRIGGER falha_atualizacao_material "
            + "BEFORE UPDATE ON material "
            + "BEGIN "
            + "SELECT RAISE(ABORT, "
            + "'Falha simulada durante atualização do material'); "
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
                "DROP TRIGGER IF EXISTS falha_atualizacao_material"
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
