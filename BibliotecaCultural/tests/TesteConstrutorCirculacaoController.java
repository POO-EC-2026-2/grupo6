
package tests;

import controller.CirculacaoController;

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
        return (EmprestimoService) java.lang.reflect.Proxy.newProxyInstance(
            EmprestimoService.class.getClassLoader(),
            new Class<?>[] { EmprestimoService.class },
            (proxy, metodo, argumentos) -> null
        );
    }

    private static ReservaService criarReservaService() {
        return (ReservaService) java.lang.reflect.Proxy.newProxyInstance(
            ReservaService.class.getClassLoader(),
            new Class<?>[] { ReservaService.class },
            (proxy, metodo, argumentos) -> null
        );
    }
}
