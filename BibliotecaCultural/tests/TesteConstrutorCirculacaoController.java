

package tests;

import java.lang.reflect.Proxy;
import java.sql.Connection;

import controller.CirculacaoController;

import persistence.GerenciadorTransacao;

import repository.AcervoRepository;
import repository.EmprestimoRepository;
import repository.LeitorRepository;
import repository.ReservaRepository;

import service.emprestimo.EmprestimoService;
import service.reserva.ReservaService;

public class TesteConstrutorCirculacaoController {

    public static void main(String[] args) {

        testarEmprestimoServiceNulo();
        testarReservaServiceNulo();

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DO CONSTRUTOR PASSARAM!"
        );
    }

    private static void testarEmprestimoServiceNulo() {

        try {
            new CirculacaoController(
                null,
                criarReservaService()
            );

            throw new AssertionError(
                "O construtor deveria rejeitar EmprestimoService nulo."
            );

        } catch (IllegalArgumentException esperado) {
            System.out.println(
                "OK: EmprestimoService nulo rejeitado."
            );
        }
    }

    private static void testarReservaServiceNulo() {

        try {
            new CirculacaoController(
                criarEmprestimoService(),
                null
            );

            throw new AssertionError(
                "O construtor deveria rejeitar ReservaService nulo."
            );

        } catch (IllegalArgumentException esperado) {
            System.out.println(
                "OK: ReservaService nulo rejeitado."
            );
        }
    }

    private static EmprestimoService criarEmprestimoService() {

        return new EmprestimoService(
            criarProxy(EmprestimoRepository.class),
            criarProxy(LeitorRepository.class),
            criarProxy(AcervoRepository.class),
            criarProxy(ReservaRepository.class),
            criarGerenciadorTransacao()
        );
    }

    private static ReservaService criarReservaService() {

        return new ReservaService(
            criarProxy(ReservaRepository.class),
            criarProxy(LeitorRepository.class),
            criarProxy(AcervoRepository.class),
            criarProxy(EmprestimoRepository.class),
            criarGerenciadorTransacao()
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

