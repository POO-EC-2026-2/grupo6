
package tests;

import java.lang.reflect.Proxy;

import repository.EmprestimoRepository;
import repository.LeitorRepository;
import repository.AcervoRepository;
import repository.ReservaRepository;

import persistence.GerenciadorTransacao;
import service.emprestimo.EmprestimoService;

public class TesteConstrutorEmprestimoService {

    public static void main(String[] args) {

        testarEmprestimoRepositoryNulo();
        testarLeitorRepositoryNulo();
        testarAcervoRepositoryNulo();
        testarReservaRepositoryNulo();
        testarGerenciadorTransacaoNulo();

        System.out.println();
        System.out.println(
            "TODAS AS VALIDACOES DO CONSTRUTOR PASSARAM!"
        );
    }

    private static void testarEmprestimoRepositoryNulo() {

        esperarIllegalArgument(
            () -> new EmprestimoService(
                null,
                criarProxy(LeitorRepository.class),
                criarProxy(AcervoRepository.class),
                criarProxy(ReservaRepository.class),
                criarProxy(GerenciadorTransacao.class)
            ),
            "O construtor deveria rejeitar EmprestimoRepository nulo."
        );

        System.out.println("OK: EmprestimoRepository nulo rejeitado.");
    }

    private static void testarLeitorRepositoryNulo() {

        esperarIllegalArgument(
            () -> new EmprestimoService(
                criarProxy(EmprestimoRepository.class),
                null,
                criarProxy(AcervoRepository.class),
                criarProxy(ReservaRepository.class),
                criarProxy(GerenciadorTransacao.class)
            ),
            "O construtor deveria rejeitar LeitorRepository nulo."
        );

        System.out.println("OK: LeitorRepository nulo rejeitado.");
    }

    private static void testarAcervoRepositoryNulo() {

        esperarIllegalArgument(
            () -> new EmprestimoService(
                criarProxy(EmprestimoRepository.class),
                criarProxy(LeitorRepository.class),
                null,
                criarProxy(ReservaRepository.class),
                criarProxy(GerenciadorTransacao.class)
            ),
            "O construtor deveria rejeitar AcervoRepository nulo."
        );

        System.out.println("OK: AcervoRepository nulo rejeitado.");
    }

    private static void testarReservaRepositoryNulo() {

        esperarIllegalArgument(
            () -> new EmprestimoService(
                criarProxy(EmprestimoRepository.class),
                criarProxy(LeitorRepository.class),
                criarProxy(AcervoRepository.class),
                null,
                criarProxy(GerenciadorTransacao.class)
            ),
            "O construtor deveria rejeitar ReservaRepository nulo."
        );

        System.out.println("OK: ReservaRepository nulo rejeitado.");
    }

    private static void testarGerenciadorTransacaoNulo() {

        esperarIllegalArgument(
            () -> new EmprestimoService(
                criarProxy(EmprestimoRepository.class),
                criarProxy(LeitorRepository.class),
                criarProxy(AcervoRepository.class),
                criarProxy(ReservaRepository.class),
                null
            ),
            "O construtor deveria rejeitar GerenciadorTransacao nulo."
        );

        System.out.println("OK: GerenciadorTransacao nulo rejeitado.");
    }

    @SuppressWarnings("unchecked")
    private static <T> T criarProxy(Class<T> tipo) {

        return (T) Proxy.newProxyInstance(
            tipo.getClassLoader(),
            new Class<?>[] { tipo },
            (proxy, metodo, argumentos) -> null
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
