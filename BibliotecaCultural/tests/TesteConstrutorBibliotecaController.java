
package tests;

import controller.BibliotecaController;

public class TesteConstrutorBibliotecaController {

    public static void main(String[] args) {

        testarDependenciasNulas();

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DO CONSTRUTOR PASSARAM!"
        );
    }

    private static void testarDependenciasNulas() {

        try {
            new BibliotecaController(
                null,
                null,
                null
            );

            throw new AssertionError(
                "O construtor deveria rejeitar controllers nulos."
            );

        } catch (IllegalArgumentException esperado) {

            System.out.println(
                "OK: dependencias nulas rejeitadas."
            );
        }
    }
}
