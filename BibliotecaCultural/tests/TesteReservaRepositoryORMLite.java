
package tests;

import model.ItemAcervo;
import model.Leitor;
import model.Livro;
import model.Reserva;
import model.StatusReserva;

import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;

import repository.AcervoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Testa a integração do ReservaRepositoryORMLite
 * com SQLite e ORMLite.
 */
public class TesteReservaRepositoryORMLite {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-reserva-teste-",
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

                ReservaRepositoryORMLite reservaRepository =
                    new ReservaRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                Leitor ana = executarTransacao(
                    transacao,
                    () -> leitorRepository.salvar(
                        new Leitor(
                            "Ana Silva",
                            "ana.reserva@email.com"
                        )
                    )
                );

                Leitor carlos = executarTransacao(
                    transacao,
                    () -> leitorRepository.salvar(
                        new Leitor(
                            "Carlos Souza",
                            "carlos.reserva@email.com"
                        )
                    )
                );

                Leitor maria = executarTransacao(
                    transacao,
                    () -> leitorRepository.salvar(
                        new Leitor(
                            "Maria Oliveira",
                            "maria.reserva@email.com"
                        )
                    )
                );

                ItemAcervo livro = executarTransacao(
                    transacao,
                    () -> acervoRepository.salvar(
                        new Livro(
                            "Dom Casmurro",
                            "Machado de Assis",
                            1899,
                            "9788535910663",
                            256
                        )
                    )
                );

                Reserva primeira = executarTransacao(
                    transacao,
                    () -> reservaRepository.salvar(
                        new Reserva(
                            ana,
                            livro,
                            LocalDate.now().minusDays(2)
                        )
                    )
                );

                Reserva segunda = executarTransacao(
                    transacao,
                    () -> reservaRepository.salvar(
                        new Reserva(
                            carlos,
                            livro,
                            LocalDate.now().minusDays(2)
                        )
                    )
                );

                Reserva terceira = executarTransacao(
                    transacao,
                    () -> reservaRepository.salvar(
                        new Reserva(
                            maria,
                            livro,
                            LocalDate.now().minusDays(1)
                        )
                    )
                );

                testarCadastro(
                    primeira,
                    segunda,
                    terceira,
                    ana,
                    livro
                );

                testarConsultas(
                    reservaRepository,
                    ana,
                    livro
                );

                testarFilaFIFO(
                    reservaRepository,
                    transacao,
                    primeira,
                    segunda,
                    terceira,
                    livro
                );

                testarAtualizacao(
                    reservaRepository,
                    transacao,
                    terceira
                );

                testarCancelamento(
                    reservaRepository,
                    primeira,
                    ana,
                    livro
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE RESERVAS FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarCadastro(
            Reserva primeira,
            Reserva segunda,
            Reserva terceira,
            Leitor leitor,
            ItemAcervo livro
    ) {

        verificar(
            primeira.getId() > 0
                && segunda.getId() > 0
                && terceira.getId() > 0,
            "Os IDs devem ser gerados pelo banco."
        );

        verificar(
            primeira.getId() != segunda.getId()
                && segunda.getId() != terceira.getId(),
            "As reservas devem possuir IDs diferentes."
        );

        verificar(
            primeira.getStatus() == StatusReserva.AGUARDANDO,
            "A nova reserva deveria estar aguardando."
        );

        verificar(
            primeira.getLeitor().getId() == leitor.getId(),
            "O leitor associado não foi preservado."
        );

        verificar(
            primeira.getMaterial().getId() == livro.getId(),
            "O material associado não foi preservado."
        );

        System.out.println(
            "OK: cadastro, IDs automáticos e associações."
        );
    }

    private static void testarConsultas(
            ReservaRepositoryORMLite repositorio,
            Leitor ana,
            ItemAcervo livro
    ) {

        List<Reserva> todas = repositorio.listarTodos();

        verificar(
            todas.size() == 3,
            "Deveriam existir três reservas cadastradas."
        );

        List<Reserva> porLeitor =
            repositorio.listarPorLeitor(ana.getId());

        verificar(
            porLeitor.size() == 1,
            "Ana deveria possuir uma reserva."
        );

        List<Reserva> porMaterial =
            repositorio.listarPorMaterial(livro.getId());

        verificar(
            porMaterial.size() == 3,
            "O material deveria possuir três reservas."
        );

        verificar(
            repositorio.existeReservaAtiva(livro.getId()),
            "Deveria existir reserva ativa para o material."
        );

        verificar(
            repositorio.existeReservaPorLeitor(
                ana.getId(),
                livro.getId()
            ),
            "Deveria existir reserva ativa de Ana para o material."
        );

        Optional<Reserva> encontrada =
            repositorio.buscarPorId(ana.getId());

        // O ID da reserva não é necessariamente o ID do leitor.
        verificar(
            repositorio.buscarPorId(
                porLeitor.get(0).getId()
            ).isPresent(),
            "A reserva deveria ser encontrada pelo próprio ID."
        );

        verificar(
            !repositorio.buscarPorId(999999).isPresent(),
            "Um ID inexistente não deveria retornar reserva."
        );

        System.out.println(
            "OK: consultas, associações e verificações de reservas."
        );
    }

    private static void testarFilaFIFO(
            ReservaRepositoryORMLite repositorio,
            GerenciadorTransacao transacao,
            Reserva primeira,
            Reserva segunda,
            Reserva terceira,
            ItemAcervo livro
    ) throws Exception {

        List<Reserva> fila =
            repositorio.listarFilaPorMaterial(livro.getId());

        verificar(
            fila.size() == 3,
            "A fila deveria conter as três reservas aguardando."
        );

        verificar(
            fila.get(0).getId() == primeira.getId()
                && fila.get(1).getId() == segunda.getId()
                && fila.get(2).getId() == terceira.getId(),
            "A fila não respeitou a ordem FIFO por data e ID."
        );

        Reserva proxima = repositorio
            .buscarProximaReserva(livro.getId())
            .orElseThrow(() ->
                new AssertionError(
                    "A próxima reserva deveria existir."
                )
            );

        verificar(
            proxima.getId() == primeira.getId(),
            "A primeira reserva deveria ser a próxima."
        );

        primeira.setStatus(StatusReserva.DISPONIVEL);

        verificar(
            executarTransacao(
                transacao,
                () -> repositorio.atualizar(primeira)
            ),
            "A reserva deveria ser atualizada para DISPONIVEL."
        );

        verificar(
            repositorio.listarFilaPorMaterial(
                livro.getId()
            ).size() == 2,
            "A fila de aguardando deveria excluir a reserva disponível."
        );

        Reserva proximaDisponivel = repositorio
            .buscarProximaReserva(livro.getId())
            .orElseThrow(() ->
                new AssertionError(
                    "A reserva disponível deveria continuar válida."
                )
            );

        verificar(
            proximaDisponivel.getId() == primeira.getId(),
            "A reserva DISPONIVEL deveria continuar sendo a próxima."
        );

        verificar(
            repositorio.existeReservaAtiva(livro.getId()),
            "A reserva DISPONIVEL deveria ser considerada ativa."
        );

        System.out.println(
            "OK: fila FIFO, desempate por ID e status DISPONIVEL."
        );
    }

    private static void testarAtualizacao(
            ReservaRepositoryORMLite repositorio,
            GerenciadorTransacao transacao,
            Reserva reserva
    ) throws Exception {

        reserva.setStatus(StatusReserva.ATENDIDA);

        boolean atualizada = executarTransacao(
            transacao,
            () -> repositorio.atualizar(reserva)
        );

        verificar(
            atualizada,
            "A atualização da reserva deveria funcionar."
        );

        Reserva recuperada =
            repositorio.buscarPorId(reserva.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "A reserva atualizada não foi encontrada."
                    )
                );

        verificar(
            recuperada.getStatus() == StatusReserva.ATENDIDA,
            "O novo status não foi persistido."
        );

        System.out.println(
            "OK: atualização e persistência do status."
        );
    }

    private static void testarCancelamento(
            ReservaRepositoryORMLite repositorio,
            Reserva primeira,
            Leitor ana,
            ItemAcervo livro
    ) {

        boolean cancelada =
            repositorio.removerPorId(primeira.getId());

        verificar(
            cancelada,
            "O cancelamento deveria ser concluído."
        );

        Reserva preservada =
            repositorio.buscarPorId(primeira.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "A reserva cancelada deveria continuar no histórico."
                    )
                );

        verificar(
            preservada.getStatus() == StatusReserva.CANCELADA,
            "A reserva deveria estar CANCELADA."
        );

        verificar(
            repositorio.listarTodos().size() == 3,
            "O histórico deveria preservar as três reservas."
        );

        verificar(
            !repositorio.existeReservaPorLeitor(
                ana.getId(),
                livro.getId()
            ),
            "A reserva cancelada não deveria ser considerada ativa."
        );

        verificar(
            repositorio.removerPorId(primeira.getId()) == false,
            "Uma segunda tentativa de cancelamento deveria retornar false."
        );

        verificar(
            !repositorio.removerPorId(999999),
            "O cancelamento de uma reserva inexistente deveria retornar false."
        );

        System.out.println(
            "OK: cancelamento lógico e preservação do histórico."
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
