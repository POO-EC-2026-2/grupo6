
package tests;

import controller.LeitorController;

public class TesteConstrutorLeitorController {

    public static void main(String[] args) {

        testarServicoNulo();

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DO CONSTRUTOR PASSARAM!"
        );
    }

    private static void testarServicoNulo() {

        try {
            new LeitorController(null);

            throw new AssertionError(
                "O construtor deveria rejeitar LeitorService nulo."
            );

        } catch (IllegalArgumentException esperado) {

            System.out.println(
                "OK: LeitorService nulo rejeitado."
            );
        }
    }
}
