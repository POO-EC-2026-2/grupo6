
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import exception.RegraNegocioException;
import model.ItemAcervo;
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
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;
import service.reserva.ReservaService;

public class TesteReservaService {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-reserva-service-",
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

                LeitorService leitorService = new LeitorService(
                    leitorRepository,
                    banco.getGerenciadorTransacao()
                );

                AcervoService acervoService = new AcervoService(
                    acervoRepository,
                    banco.getGerenciadorTransacao()
                );

                ReservaService reservaService = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    banco.getGerenciadorTransacao()
                );

                testarCadastroEDisponibilizacao(
                    leitorService,
                    acervoService,
                    reservaService
                );

                EmprestimoService emprestimoService = new EmprestimoService(
                    emprestimoRepository, leitorRepository, acervoRepository,
                    reservaRepository, banco.getGerenciadorTransacao()
                );
                testarFilaFIFO(
                    leitorService,
                    acervoService,
                    reservaService,
                    emprestimoService
                );

                testarBloqueios(
                    leitorService,
                    acervoService,
                    reservaService
                );

                testarCancelamento(
                    leitorService,
                    acervoService,
                    reservaService
                );
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DO RESERVASERVICE FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarCadastroEDisponibilizacao(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        Leitor leitor = leitores.cadastrar(
            "Ana Silva",
            "ana.reserva@email.com"
        );

        Livro livro = new Livro(
            "Clean Code",
            "Robert C. Martin",
            2008,
            "9780132350884",
            464
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Reserva reserva = reservas.realizarReserva(
            leitor.getId(),
            material.getId(),
            LocalDate.of(2026, 12, 10)
        );

        verificar(
            reserva.getId() > 0,
            "O ID da reserva deve ser gerado pelo banco."
        );

        verificar(
            reserva.getStatus() == StatusReserva.DISPONIVEL,
            "A primeira reserva deve ser disponibilizada."
        );

        ItemAcervo atualizado = acervo.buscarPorId(
            material.getId()
        ).orElseThrow(() ->
            new AssertionError("Material não encontrado.")
        );

        verificar(
            !atualizado.isDisponivel(),
            "O material reservado deve ficar indisponível."
        );

        verificar(
            reservas.buscarReservaPorId(reserva.getId()).isPresent(),
            "A reserva deve estar persistida."
        );

        System.out.println(
            "OK: cadastro e disponibilizacao automatica."
        );
    }

    private static void testarFilaFIFO(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas,
            EmprestimoService emprestimos
    ) {

        Leitor primeiro = leitores.cadastrar(
            "Carlos Souza",
            "carlos.fifo@email.com"
        );

        Leitor segundo = leitores.cadastrar(
            "Mariana Lima",
            "mariana.fifo@email.com"
        );

        Livro livro = new Livro(
            "Domain Driven Design",
            "Eric Evans",
            2003,
            "9780321125217",
            560
        );

        ItemAcervo material = acervo.cadastrar(livro);
        Leitor tomador = leitores.cadastrar("Leitor do emprestimo FIFO", "tomador.fifo@email.com");
        model.Emprestimo emprestimo = emprestimos.realizarEmprestimo(
            tomador.getId(), material.getId(), LocalDate.of(2026, 12, 7)
        );

        Reserva antiga = reservas.realizarReserva(
            segundo.getId(),
            material.getId(),
            LocalDate.of(2026, 12, 8)
        );

        Reserva recente = reservas.realizarReserva(
            primeiro.getId(),
            material.getId(),
            LocalDate.of(2026, 12, 10)
        );

        verificar(
            antiga.getStatus() == StatusReserva.AGUARDANDO,
            "A primeira reserva deve aguardar."
        );

        verificar(
            recente.getStatus() == StatusReserva.AGUARDANDO,
            "A segunda reserva deve aguardar."
        );

        emprestimos.registrarDevolucao(emprestimo.getId(), LocalDate.of(2026, 12, 11));

        Reserva primeiraAtualizada = reservas.buscarReservaPorId(
            antiga.getId()
        ).orElseThrow(() ->
            new AssertionError("Reserva antiga não encontrada.")
        );

        Reserva segundaAtualizada = reservas.buscarReservaPorId(
            recente.getId()
        ).orElseThrow(() ->
            new AssertionError("Reserva recente não encontrada.")
        );

        verificar(
            primeiraAtualizada.getStatus() == StatusReserva.DISPONIVEL,
            "A reserva mais antiga deve ser disponibilizada primeiro."
        );

        verificar(
            segundaAtualizada.getStatus() == StatusReserva.AGUARDANDO,
            "A reserva mais recente deve continuar aguardando."
        );

        System.out.println("OK: fila FIFO.");
    }

    private static void testarBloqueios(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        Leitor leitor = leitores.cadastrar(
            "Pedro Santos",
            "pedro.bloqueio@email.com"
        );

        Livro livro = new Livro(
            "Refactoring",
            "Martin Fowler",
            1999,
            "9780201485677",
            448
        );

        ItemAcervo material = acervo.cadastrar(livro);

        reservas.realizarReserva(
            leitor.getId(),
            material.getId(),
            LocalDate.of(2026, 12, 11)
        );

        boolean duplicidadeBloqueada = false;

        try {
            reservas.realizarReserva(
                leitor.getId(),
                material.getId(),
                LocalDate.of(2026, 12, 12)
            );
        } catch (RegraNegocioException erro) {
            duplicidadeBloqueada = true;
        }

        verificar(
            duplicidadeBloqueada,
            "Reservas duplicadas devem ser bloqueadas."
        );

        Leitor inativo = leitores.cadastrar(
            "Leitor Inativo",
            "inativo.reserva@email.com"
        );

        leitores.inativar(inativo.getId());

        boolean leitorBloqueado = false;

        try {
            reservas.realizarReserva(
                inativo.getId(),
                material.getId(),
                LocalDate.of(2026, 12, 12)
            );
        } catch (RegraNegocioException erro) {
            leitorBloqueado = true;
        }

        verificar(
            leitorBloqueado,
            "Leitores inativos nao podem reservar."
        );

        Leitor leitorAtivo = leitores.cadastrar(
            "Lucas Oliveira",
            "lucas.reserva@email.com"
        );

        Livro livroInativo = new Livro(
            "Livro Inativo",
            "Autor Teste",
            2020,
            "9780000000001",
            200
        );

        ItemAcervo materialInativo = acervo.cadastrar(livroInativo);
        acervo.inativar(materialInativo.getId());

        boolean materialBloqueado = false;

        try {
            reservas.realizarReserva(
                leitorAtivo.getId(),
                materialInativo.getId(),
                LocalDate.of(2026, 12, 12)
            );
        } catch (RegraNegocioException erro) {
            materialBloqueado = true;
        }

        verificar(
            materialBloqueado,
            "Materiais inativos nao podem receber reservas."
        );

        System.out.println(
            "OK: bloqueios de duplicidade e entidades inativas."
        );
    }

    private static void testarCancelamento(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        Leitor leitor = leitores.cadastrar(
            "Fernanda Costa",
            "fernanda.cancelamento@email.com"
        );

        Livro livro = new Livro(
            "Clean Architecture",
            "Robert C. Martin",
            2017,
            "9780134494166",
            432
        );

        ItemAcervo material = acervo.cadastrar(livro);

        Reserva reserva = reservas.realizarReserva(
            leitor.getId(),
            material.getId(),
            LocalDate.of(2026, 12, 11)
        );

        int quantidadeAntes = reservas.listarReservasPorMaterial(
            material.getId()
        ).size();

        reservas.cancelarReserva(reserva.getId());

        Reserva cancelada = reservas.buscarReservaPorId(
            reserva.getId()
        ).orElseThrow(() ->
            new AssertionError("Reserva cancelada nao encontrada.")
        );

        verificar(
            cancelada.getStatus() == StatusReserva.CANCELADA,
            "A reserva deve ficar CANCELADA."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).size() == quantidadeAntes,
            "O cancelamento deve preservar o historico."
        );

        ItemAcervo materialAtualizado = acervo.buscarPorId(
            material.getId()
        ).orElseThrow(() ->
            new AssertionError("Material nao encontrado.")
        );

        verificar(
            materialAtualizado.isDisponivel(),
            "O material deve voltar a ficar disponivel."
        );

        boolean segundoCancelamentoBloqueado = false;

        try {
            reservas.cancelarReserva(reserva.getId());
        } catch (RegraNegocioException erro) {
            segundoCancelamentoBloqueado = true;
        }

        verificar(
            segundoCancelamentoBloqueado,
            "Uma reserva cancelada nao pode ser cancelada novamente."
        );

        System.out.println(
            "OK: cancelamento logico e preservacao do historico."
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
