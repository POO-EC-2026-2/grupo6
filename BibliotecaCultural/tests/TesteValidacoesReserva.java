package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import exception.RegraNegocioException;
import model.ItemAcervo;
import model.Leitor;
import model.Livro;
import model.Reserva;
import persistence.ConexaoBanco;
import persistence.GerenciadorTransacao;
import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;
import service.acervo.AcervoService;
import service.leitor.LeitorService;
import service.reserva.ReservaService;

public class TesteValidacoesReserva {

    private static int contadorISBN = 1;

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-validacoes-reserva-",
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
                    transacao
                );

                AcervoService acervo = new AcervoService(
                    acervoRepository,
                    transacao
                );

                ReservaService reservas = new ReservaService(
                    reservaRepository,
                    leitorRepository,
                    acervoRepository,
                    emprestimoRepository,
                    transacao
                );

                testarIdsInvalidos(reservas, transacao);
                testarDataNula(leitores, acervo, reservas, transacao);
                testarLeitorInexistente(acervo, reservas);
                testarMaterialInexistente(leitores, reservas);
                testarLeitorInativo(leitores, acervo, reservas);
                testarMaterialInativo(leitores, acervo, reservas);
                testarReservaDuplicada(leitores, acervo, reservas);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE VALIDACAO DE RESERVAS PASSARAM!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarIdsInvalidos(
            ReservaService reservas,
            GerenciadorTransacao transacao
    ) {

        esperarIllegalArgument(
            () -> reservas.realizarReserva(
                0, 1, LocalDate.now()
            ),
            "ID de leitor zero deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> reservas.realizarReserva(
                -1, 1, LocalDate.now()
            ),
            "ID de leitor negativo deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> reservas.realizarReserva(
                1, 0, LocalDate.now()
            ),
            "ID de material zero deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> reservas.realizarReserva(
                1, -1, LocalDate.now()
            ),
            "ID de material negativo deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> reservas.buscarReservaPorId(0),
            "ID de reserva inválido deveria ser rejeitado."
        );

        esperarIllegalArgument(
            () -> reservas.cancelarReserva(-1),
            "ID negativo de reserva deveria ser rejeitado."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "IDs inválidos não deveriam iniciar transações."
        );

        System.out.println(
            "OK: identificadores inválidos rejeitados sem transação."
        );
    }

    private static void testarDataNula(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas,
            GerenciadorTransacao transacao
    ) {

        Leitor leitor = novoLeitor(leitores, "Data Nula");
        ItemAcervo material = novoLivro(acervo);

        esperarIllegalArgument(
            () -> reservas.realizarReserva(
                leitor.getId(),
                material.getId(),
                null
            ),
            "Reserva com data nula deveria ser rejeitada."
        );

        verificar(
            !transacao.isTransacaoAtiva(),
            "Data nula não deveria iniciar transação."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).isEmpty(),
            "Data nula não deveria criar reserva."
        );

        System.out.println(
            "OK: data nula rejeitada sem transação ou persistência."
        );
    }

    private static void testarLeitorInexistente(
            AcervoService acervo,
            ReservaService reservas
    ) {

        ItemAcervo material = novoLivro(acervo);

        esperarRegraNegocio(
            () -> reservas.realizarReserva(
                999999,
                material.getId(),
                LocalDate.now()
            ),
            "Leitor inexistente deveria ser rejeitado."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).isEmpty(),
            "Leitor inexistente não deveria gerar reserva."
        );

        System.out.println("OK: leitor inexistente rejeitado.");
    }

    private static void testarMaterialInexistente(
            LeitorService leitores,
            ReservaService reservas
    ) {

        Leitor leitor = novoLeitor(
            leitores,
            "Material Inexistente"
        );

        esperarRegraNegocio(
            () -> reservas.realizarReserva(
                leitor.getId(),
                999999,
                LocalDate.now()
            ),
            "Material inexistente deveria ser rejeitado."
        );

        verificar(
            reservas.listarReservasPorLeitor(
                leitor.getId()
            ).isEmpty(),
            "Material inexistente não deveria gerar reserva."
        );

        System.out.println("OK: material inexistente rejeitado.");
    }

    private static void testarLeitorInativo(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        Leitor leitor = novoLeitor(
            leitores,
            "Leitor Inativo"
        );

        ItemAcervo material = novoLivro(acervo);

        leitores.inativar(leitor.getId());

        esperarRegraNegocio(
            () -> reservas.realizarReserva(
                leitor.getId(),
                material.getId(),
                LocalDate.now()
            ),
            "Leitor inativo deveria ser impedido de reservar."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).isEmpty(),
            "Leitor inativo não deveria gerar reserva."
        );

        System.out.println("OK: leitor inativo rejeitado.");
    }

    private static void testarMaterialInativo(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        Leitor leitor = novoLeitor(
            leitores,
            "Material Inativo"
        );

        ItemAcervo material = novoLivro(acervo);

        acervo.inativar(material.getId());

        esperarRegraNegocio(
            () -> reservas.realizarReserva(
                leitor.getId(),
                material.getId(),
                LocalDate.now()
            ),
            "Material inativo deveria ser impedido de receber reserva."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).isEmpty(),
            "Material inativo não deveria gerar reserva."
        );

        System.out.println("OK: material inativo rejeitado.");
    }

    private static void testarReservaDuplicada(
            LeitorService leitores,
            AcervoService acervo,
            ReservaService reservas
    ) {

        Leitor leitor = novoLeitor(
            leitores,
            "Reserva Duplicada"
        );

        ItemAcervo material = novoLivro(acervo);

        Reserva primeira = reservas.realizarReserva(
            leitor.getId(),
            material.getId(),
            LocalDate.now()
        );

        verificar(
            primeira.getId() > 0,
            "A primeira reserva deveria ser registrada."
        );

        esperarRegraNegocio(
            () -> reservas.realizarReserva(
                leitor.getId(),
                material.getId(),
                LocalDate.now().plusDays(1)
            ),
            "Reserva duplicada deveria ser rejeitada."
        );

        verificar(
            reservas.listarReservasPorMaterial(
                material.getId()
            ).size() == 1,
            "A tentativa duplicada não deveria criar outro registro."
        );

        verificar(
            reservas.buscarReservaPorId(
                primeira.getId()
            ).isPresent(),
            "A reserva original deveria permanecer registrada."
        );

        System.out.println(
            "OK: duplicidade rejeitada e histórico preservado."
        );
    }

    private static Leitor novoLeitor(
            LeitorService leitores,
            String identificacao
    ) {

        return leitores.cadastrar(
            "Leitor " + identificacao,
            identificacao.toLowerCase().replace(" ", ".")
                + "@validacao.theoria.com"
        );
    }

    private static ItemAcervo novoLivro(
            AcervoService acervo
    ) {

        String isbn = String.format(
            "978000000%04d",
            contadorISBN++
        );

        Livro livro = new Livro(
            "Livro de Validacao " + contadorISBN,
            "Autor de Teste",
            2020,
            isbn,
            200
        );

        return acervo.cadastrar(livro);
    }

    private static void esperarIllegalArgument(
            Runnable operacao,
            String mensagem
    ) {

        boolean rejeitado = false;

        try {
            operacao.run();
        } catch (IllegalArgumentException erro) {
            rejeitado = true;
        }

        verificar(rejeitado, mensagem);
    }

    private static void esperarRegraNegocio(
            Runnable operacao,
            String mensagem
    ) {

        boolean rejeitado = false;

        try {
            operacao.run();
        } catch (RegraNegocioException erro) {
            rejeitado = true;
        }

        verificar(rejeitado, mensagem);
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
