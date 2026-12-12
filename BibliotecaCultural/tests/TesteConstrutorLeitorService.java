
package tests;

import service.leitor.LeitorService;

public class TesteConstrutorLeitorService {

    public static void main(String[] args) {

        testarRepositorioNulo();
        testarGerenciadorTransacaoNulo();

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DO CONSTRUTOR PASSARAM!"
        );
    }

    private static void testarRepositorioNulo() {

        esperarIllegalArgument(
            () -> new LeitorService(null, null),
            "O construtor deveria rejeitar repositório nulo."
        );

        System.out.println(
            "OK: repositório nulo rejeitado."
        );
    }

    private static void testarGerenciadorTransacaoNulo() {

        esperarIllegalArgument(
            () -> new LeitorService(
                id -> java.util.Optional.empty(),
                null
            ),
            "O construtor deveria rejeitar gerenciador nulo."
        );

        System.out.println(
            "OK: gerenciador de transações nulo rejeitado."
        );
    }

    private static void esperarIllegalArgument(
            Acao acao,
            String mensagem
    ) {

        try {
            acao.executar();

            throw new AssertionError(mensagem);

        } catch (IllegalArgumentException esperado) {
            // Resultado esperado.
        }
    }

    private interface Acao {
        void executar();
    }
}
