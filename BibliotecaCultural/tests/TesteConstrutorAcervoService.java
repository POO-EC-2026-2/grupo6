
package tests;

import java.lang.reflect.Proxy;

import repository.AcervoRepository;
import service.acervo.AcervoService;

public class TesteConstrutorAcervoService {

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
            () -> new AcervoService(null, null),
            "O construtor deveria rejeitar repositório nulo."
        );

        System.out.println(
            "OK: repositório nulo rejeitado."
        );
    }

    private static void testarGerenciadorTransacaoNulo() {

        AcervoRepository repositorio =
            (AcervoRepository) Proxy.newProxyInstance(
                AcervoRepository.class.getClassLoader(),
                new Class<?>[] { AcervoRepository.class },
                (proxy, metodo, argumentos) -> null
            );

        esperarIllegalArgument(
            () -> new AcervoService(repositorio, null),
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
