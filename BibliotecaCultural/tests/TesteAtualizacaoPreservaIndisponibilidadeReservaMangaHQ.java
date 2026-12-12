
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import model.Leitor;
import model.MangaHQs;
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

public class TesteAtualizacaoPreservaIndisponibilidadeReservaMangaHQ {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-reservado-manga-",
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
            "TODOS OS TESTES DE RESERVA DE MANGA/HQ PASSARAM!"
        );
    }

    private static void testarAtualizacaoDuranteReserva(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        Leitor leitor = leitores.cadastrar(
            "Leitor Reserva Manga HQ",
            "reserva.manga@theoria.com"
        );

        MangaHQs original = new MangaHQs(
            "Manga Original",
            "Autor Original",
            2023,
            1,
            "Editora Original",
            "Mangá"
        );

        MangaHQs referenciaAntiga = (MangaHQs) acervo.cadastrar(
            original
        );

        int materialId = referenciaAntiga.getId();

        verificar(
            referenciaAntiga.isDisponivel(),
            "O mangá deveria começar disponível."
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

        MangaHQs reservado = (MangaHQs) acervo.buscarPorId(materialId)
            .orElseThrow(() ->
                new AssertionError("Mangá/HQ não encontrado.")
            );

        verificar(
            reservado.isAtivo(),
            "O mangá/HQ deveria continuar ativo."
        );

        verificar(
            !reservado.isDisponivel(),
            "O mangá/HQ deveria ficar indisponível após a reserva."
        );

        verificar(
            referenciaAntiga.isDisponivel(),
            "A referência antiga deveria continuar desatualizada."
        );

        referenciaAntiga.setTitulo("Manga Atualizado");
        referenciaAntiga.setAutor("Autor Atualizado");
        referenciaAntiga.setAnoPublicacao(2025);
        referenciaAntiga.setVolume(5);
        referenciaAntiga.setEditora("Editora Atualizada");
        referenciaAntiga.setTipo("HQ");

        verificar(
            acervo.atualizar(referenciaAntiga),
            "A atualização deveria ser realizada."
        );

        MangaHQs consultado = (MangaHQs) acervo.buscarPorId(materialId)
            .orElseThrow(() ->
                new AssertionError("Mangá/HQ atualizado não encontrado.")
            );

        verificar(
            "Manga Atualizado".equals(consultado.getTitulo()),
            "O novo título deveria ser persistido."
        );

        verificar(
            "Autor Atualizado".equals(consultado.getAutor()),
            "O novo autor deveria ser persistido."
        );

        verificar(
            consultado.getAnoPublicacao() == 2025,
            "O novo ano deveria ser persistido."
        );

        verificar(
            consultado.getVolume() == 5,
            "O novo volume deveria ser persistido."
        );

        verificar(
            "Editora Atualizada".equals(consultado.getEditora()),
            "A nova editora deveria ser persistida."
        );

        verificar(
            "HQ".equals(consultado.getTipo()),
            "O novo tipo deveria ser persistido."
        );

        verificar(
            consultado.isAtivo(),
            "O material deveria continuar ativo."
        );

        verificar(
            !consultado.isDisponivel(),
            "A atualização não deveria liberar o material reservado."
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
        System.out.println("OK: dados comuns atualizados.");
        System.out.println("OK: dados específicos atualizados.");
        System.out.println("OK: material permaneceu ativo.");
        System.out.println("OK: material permaneceu indisponível.");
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
