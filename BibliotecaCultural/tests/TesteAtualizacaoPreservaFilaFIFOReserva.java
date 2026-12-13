
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import model.Leitor;
import model.Livro;
import model.Reserva;
import model.StatusReserva;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.leitor.LeitorService;
import service.reserva.ReservaService;

public class TesteAtualizacaoPreservaFilaFIFOReserva {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-fila-fifo-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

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

                testarAtualizacaoComFilaFIFO(
                    leitores,
                    acervo,
                    reservas
                );
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE PRESERVACAO FIFO PASSARAM!"
        );
    }

    private static void testarAtualizacaoComFilaFIFO(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        LocalDate hoje = LocalDate.now();

        Leitor leitor1 = leitores.cadastrar(
            "Leitor FIFO Atualizacao 1",
            "fifo.atualizacao1@theoria.com"
        );

        Leitor leitor2 = leitores.cadastrar(
            "Leitor FIFO Atualizacao 2",
            "fifo.atualizacao2@theoria.com"
        );

        Leitor leitor3 = leitores.cadastrar(
            "Leitor FIFO Atualizacao 3",
            "fifo.atualizacao3@theoria.com"
        );

        Livro original = new Livro(
            "Livro Original FIFO",
            "Autor Original",
            2022,
            "9780000000941",
            250
        );

        Livro referenciaAntiga = (Livro) acervo.cadastrar(
            original
        );

        int materialId = referenciaAntiga.getId();

        Livro materialPersistido = (Livro) acervo.buscarPorId(
            materialId
        ).orElseThrow(() ->
            new AssertionError("Livro não encontrado.")
        );

        materialPersistido.setDisponivel(false);

        verificar(
            acervo.atualizar(materialPersistido),
            "Não foi possível deixar o livro indisponível."
        );

        verificar(
            referenciaAntiga.isDisponivel(),
            "A referência antiga deveria continuar desatualizada."
        );

        Reserva reserva1 = reservas.realizarReserva(
            leitor1.getId(),
            materialId,
            hoje
        );

        Reserva reserva2 = reservas.realizarReserva(
            leitor2.getId(),
            materialId,
            hoje.plusDays(1)
        );

        Reserva reserva3 = reservas.realizarReserva(
            leitor3.getId(),
            materialId,
            hoje.plusDays(2)
        );

        verificar(
            reserva1.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deveria ser disponibilizada."
        );

        verificar(
            reserva2.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva deveria aguardar."
        );

        verificar(
            reserva3.getStatus() == StatusReserva.AGUARDANDO,
            "A terceira reserva deveria aguardar."
        );

        referenciaAntiga.setTitulo("Livro Atualizado FIFO");
        referenciaAntiga.setAutor("Autor Atualizado FIFO");
        referenciaAntiga.setAnoPublicacao(2025);
        referenciaAntiga.setIsbn("9780000000942");
        referenciaAntiga.setNumeroPaginas(400);

        verificar(
            acervo.atualizar(referenciaAntiga),
            "A atualização deveria ser realizada."
        );

        Livro consultado = (Livro) acervo.buscarPorId(materialId)
            .orElseThrow(() ->
                new AssertionError("Livro atualizado não encontrado.")
            );

        verificar(
            "Livro Atualizado FIFO".equals(consultado.getTitulo()),
            "O título atualizado não foi persistido."
        );

        verificar(
            "Autor Atualizado FIFO".equals(consultado.getAutor()),
            "O autor atualizado não foi persistido."
        );

        verificar(
            consultado.getAnoPublicacao() == 2025,
            "O ano atualizado não foi persistido."
        );

        verificar(
            "9780000000942".equals(consultado.getIsbn()),
            "O ISBN atualizado não foi persistido."
        );

        verificar(
            consultado.getNumeroPaginas() == 400,
            "A quantidade de páginas não foi atualizada."
        );

        verificar(
            consultado.isAtivo(),
            "O livro deveria continuar ativo."
        );

        verificar(
            !consultado.isDisponivel(),
            "O livro não deveria ser liberado pela atualização."
        );

        Reserva primeiraConsultada = reservas.buscarReservaPorId(
            reserva1.getId()
        ).orElseThrow(() ->
            new AssertionError("Primeira reserva não encontrada.")
        );

        Reserva segundaConsultada = reservas.buscarReservaPorId(
            reserva2.getId()
        ).orElseThrow(() ->
            new AssertionError("Segunda reserva não encontrada.")
        );

        Reserva terceiraConsultada = reservas.buscarReservaPorId(
            reserva3.getId()
        ).orElseThrow(() ->
            new AssertionError("Terceira reserva não encontrada.")
        );

        verificar(
            primeiraConsultada.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deveria continuar DISPONIVEL."
        );

        verificar(
            segundaConsultada.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva deveria continuar AGUARDANDO."
        );

        verificar(
            terceiraConsultada.getStatus() == StatusReserva.AGUARDANDO,
            "A terceira reserva deveria continuar AGUARDANDO."
        );

        List<Reserva> fila = reservas.consultarFila(materialId);

        verificar(
            fila.size() == 2,
            "A fila deveria conter exatamente duas reservas aguardando."
        );

        verificar(
            fila.get(0).getId() == reserva2.getId(),
            "A segunda reserva deveria ser a primeira da fila."
        );

        verificar(
            fila.get(1).getId() == reserva3.getId(),
            "A terceira reserva deveria ser a segunda da fila."
        );

        verificar(
            reservas.consultarProximaReserva(materialId)
                .orElseThrow(() ->
                    new AssertionError("Próxima reserva não encontrada.")
                ).getId() == reserva1.getId(),
            "A próxima reserva deveria continuar sendo a disponibilizada."
        );

        System.out.println("OK: três reservas cadastradas.");
        System.out.println("OK: primeira reserva disponibilizada.");
        System.out.println("OK: duas reservas permaneceram aguardando.");
        System.out.println("OK: dados do livro atualizados.");
        System.out.println("OK: livro permaneceu indisponível.");
        System.out.println("OK: estados das reservas preservados.");
        System.out.println("OK: ordem FIFO preservada.");
        System.out.println("OK: próxima reserva preservada.");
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
