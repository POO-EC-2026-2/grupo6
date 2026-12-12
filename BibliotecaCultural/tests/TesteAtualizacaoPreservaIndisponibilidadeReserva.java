
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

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

public class TesteAtualizacaoPreservaIndisponibilidadeReserva {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-reservado-",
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

                testarAtualizacaoDuranteReserva(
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
            "TODOS OS TESTES DE INDISPONIBILIDADE POR RESERVA PASSARAM!"
        );
    }

    private static void testarAtualizacaoDuranteReserva(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        Leitor leitor = leitores.cadastrar(
            "Leitor Atualizacao Reserva",
            "atualizacao.reserva@theoria.com"
        );

        Livro original = new Livro(
            "Livro Original Reserva",
            "Autor Original",
            2023,
            "9780000000931",
            250
        );

        Livro referenciaAntiga = (Livro) acervo.cadastrar(
            original
        );

        int materialId = referenciaAntiga.getId();

        verificar(
            referenciaAntiga.isDisponivel(),
            "O livro deveria começar disponível."
        );

        Reserva reserva = reservas.realizarReserva(
            leitor.getId(),
            materialId,
            LocalDate.now()
        );

        verificar(
            reserva.getStatus() == StatusReserva.DISPONIVEL,
            "A reserva deveria ser disponibilizada."
        );

        Livro reservado = (Livro) acervo.buscarPorId(materialId)
            .orElseThrow(() ->
                new AssertionError("Livro não encontrado.")
            );

        verificar(
            reservado.isAtivo(),
            "O livro reservado deveria continuar ativo."
        );

        verificar(
            !reservado.isDisponivel(),
            "O livro deveria ficar indisponível após a reserva."
        );

        verificar(
            referenciaAntiga.isDisponivel(),
            "A referência antiga deveria continuar desatualizada."
        );

        referenciaAntiga.setTitulo("Livro Atualizado Reserva");
        referenciaAntiga.setAutor("Autor Atualizado Reserva");
        referenciaAntiga.setAnoPublicacao(2025);
        referenciaAntiga.setIsbn("9780000000932");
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
            "Livro Atualizado Reserva".equals(consultado.getTitulo()),
            "O novo título deveria ser persistido."
        );

        verificar(
            "Autor Atualizado Reserva".equals(consultado.getAutor()),
            "O novo autor deveria ser persistido."
        );

        verificar(
            consultado.getAnoPublicacao() == 2025,
            "O novo ano deveria ser persistido."
        );

        verificar(
            "9780000000932".equals(consultado.getIsbn()),
            "O novo ISBN deveria ser persistido."
        );

        verificar(
            consultado.getNumeroPaginas() == 400,
            "A quantidade de páginas deveria ser atualizada."
        );

        verificar(
            consultado.isAtivo(),
            "O livro deveria continuar ativo."
        );

        verificar(
            !consultado.isDisponivel(),
            "A atualização não deveria liberar o livro reservado."
        );

        Reserva reservaConsultada = reservas.buscarReservaPorId(
            reserva.getId()
        ).orElseThrow(() ->
            new AssertionError("Reserva não encontrada.")
        );

        verificar(
            reservaConsultada.getStatus() == StatusReserva.DISPONIVEL,
            "A atualização não deveria alterar o estado da reserva."
        );

        verificar(
            reservas.consultarFila(materialId).isEmpty(),
            "Uma reserva DISPONIVEL nao pertence a fila de espera."
        );
        verificar(
            reservas.consultarProximaReserva(materialId)
                .map(Reserva::getId).orElse(-1) == reserva.getId(),
            "A reserva disponibilizada deveria continuar sendo a proxima."
        );

        System.out.println("OK: reserva criada e disponibilizada.");
        System.out.println("OK: referência antiga desatualizada.");
        System.out.println("OK: dados do livro atualizados.");
        System.out.println("OK: livro permaneceu ativo.");
        System.out.println("OK: livro permaneceu indisponível.");
        System.out.println("OK: reserva permaneceu DISPONIVEL.");
        System.out.println("OK: fila de reservas preservada.");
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
