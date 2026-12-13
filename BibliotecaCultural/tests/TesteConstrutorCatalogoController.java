
package tests;

import controller.CatalogoController;

public class TesteConstrutorCatalogoController {

    public static void main(String[] args) {

        testarAcervoServiceNulo();

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DO CONSTRUTOR PASSARAM!"
        );
    }

    private static void testarAcervoServiceNulo() {

        try {
            new CatalogoController(null);

            throw new AssertionError(
                "O construtor deveria rejeitar AcervoService nulo."
            );

        } catch (IllegalArgumentException esperado) {
            System.out.println(
                "OK: AcervoService nulo rejeitado."
            );
        }
    }
}
