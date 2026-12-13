

package tests;

import java.lang.reflect.Proxy;
import java.sql.Connection;

import controller.BibliotecaController;
import controller.CatalogoController;
import controller.LeitorController;
import controller.CirculacaoController;

import persistence.GerenciadorTransacao;

import repository.AcervoRepository;
import repository.LeitorRepository;
import repository.EmprestimoRepository;
import repository.ReservaRepository;

import service.acervo.AcervoService;
import service.leitor.LeitorService;
import service.emprestimo.EmprestimoService;
import service.reserva.ReservaService;

public class TesteConstrutorBibliotecaController {

    public static void main(String[] args) {

        testarCatalogoControllerNulo();
        testarLeitorControllerNulo();
        testarCirculacaoControllerNulo();

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DO CONSTRUTOR PASSARAM!"
        );
    }

    private static void testarCatalogoControllerNulo() {

        try {
            new BibliotecaController(
                null,
                criarLeitorController(),
                criarCirculacaoController()
            );

            throw new AssertionError(
                "O construtor deveria rejeitar CatalogoController nulo."
            );

        } catch (IllegalArgumentException esperado) {
            System.out.println(
                "OK: CatalogoController nulo rejeitado."
            );
        }
    }

    private static void testarLeitorControllerNulo() {

        try {
            new BibliotecaController(
                criarCatalogoController(),
                null,
                criarCirculacaoController()
            );

            throw new AssertionError(
                "O construtor deveria rejeitar LeitorController nulo."
            );

        } catch (IllegalArgumentException esperado) {
            System.out.println(
                "OK: LeitorController nulo rejeitado."
            );
        }
    }

    private static void testarCirculacaoControllerNulo() {

        try {
            new BibliotecaController(
                criarCatalogoController(),
                criarLeitorController(),
                null
            );

            throw new AssertionError(
                "O construtor deveria rejeitar CirculacaoController nulo."
            );

        } catch (IllegalArgumentException esperado) {
            System.out.println(
                "OK: CirculacaoController nulo rejeitado."
            );
        }
    }

    private static CatalogoController criarCatalogoController() {

        AcervoService service = new AcervoService(
            criarProxy(AcervoRepository.class),
            criarGerenciadorTransacao()
        );

        return new CatalogoController(service);
    }

    private static LeitorController criarLeitorController() {

        LeitorService service = new LeitorService(
            criarProxy(LeitorRepository.class),
            criarGerenciadorTransacao()
        );

        return new LeitorController(service);
    }

    private static CirculacaoController criarCirculacaoController() {

        EmprestimoService emprestimoService =
            new EmprestimoService(
                criarProxy(EmprestimoRepository.class),
                criarProxy(LeitorRepository.class),
                criarProxy(AcervoRepository.class),
                criarProxy(ReservaRepository.class),
                criarGerenciadorTransacao()
            );

        ReservaService reservaService =
            new ReservaService(
                criarProxy(ReservaRepository.class),
                criarProxy(LeitorRepository.class),
                criarProxy(AcervoRepository.class),
                criarProxy(EmprestimoRepository.class),
                criarGerenciadorTransacao()
            );

        return new CirculacaoController(
            emprestimoService,
            reservaService
        );
    }

    @SuppressWarnings("unchecked")
    private static <T> T criarProxy(Class<T> tipo) {

        return (T) Proxy.newProxyInstance(
            tipo.getClassLoader(),
            new Class<?>[] { tipo },
            (proxy, metodo, argumentos) -> {

                Class<?> retorno = metodo.getReturnType();

                if (retorno == boolean.class) {
                    return false;
                }

                if (retorno == int.class) {
                    return 0;
                }

                if (retorno == long.class) {
                    return 0L;
                }

                return null;
            }
        );
    }

    private static GerenciadorTransacao criarGerenciadorTransacao() {

        Connection conexao = (Connection) Proxy.newProxyInstance(
            Connection.class.getClassLoader(),
            new Class<?>[] { Connection.class },
            (proxy, metodo, argumentos) -> {

                if (metodo.getName().equals("getAutoCommit")) {
                    return true;
                }

                if (metodo.getReturnType() == boolean.class) {
                    return false;
                }

                if (metodo.getReturnType() == int.class) {
                    return 0;
                }

                return null;
            }
        );

        return new GerenciadorTransacao(conexao);
    }
}

