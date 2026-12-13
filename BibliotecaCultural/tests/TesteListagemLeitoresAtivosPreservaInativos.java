
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import model.Leitor;
import persistence.ConexaoBanco;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

public class TesteListagemLeitoresAtivosPreservaInativos {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-listagem-leitores-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                LeitorRepositoryORMLite repositorio =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                LeitorService leitores = new LeitorService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarListagens(leitores);
            }

        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE LISTAGEM DE LEITORES PASSARAM!"
        );
    }

    private static void testarListagens(LeitorService leitores) {

        Leitor primeiro = leitores.cadastrar(
            "Leitor Ativo",
            "ativo@theoria.com"
        );

        Leitor segundo = leitores.cadastrar(
            "Leitor Inativo",
            "inativo@theoria.com"
        );

        Leitor terceiro = leitores.cadastrar(
            "Outro Leitor Ativo",
            "outro@theoria.com"
        );

        verificar(
            leitores.inativar(segundo.getId()),
            "O segundo leitor deveria ser inativado."
        );

        List<Leitor> todos = leitores.listarTodos();
        List<Leitor> ativos = leitores.listarAtivos();

        verificar(
            todos.size() == 3,
            "A listagem geral deveria conter os três leitores."
        );

        verificar(
            ativos.size() == 2,
            "A listagem de ativos deveria conter somente dois leitores."
        );

        verificar(
            contemId(todos, primeiro.getId())
                && contemId(todos, segundo.getId())
                && contemId(todos, terceiro.getId()),
            "A listagem geral deveria preservar todos os registros."
        );

        verificar(
            contemId(ativos, primeiro.getId())
                && contemId(ativos, terceiro.getId()),
            "Os leitores ativos deveriam aparecer na listagem de ativos."
        );

        verificar(
            !contemId(ativos, segundo.getId()),
            "O leitor inativo não deveria aparecer na listagem de ativos."
        );

        verificar(
            leitores.buscarPorId(segundo.getId())
                .orElseThrow()
                .isAtivo() == false,
            "O registro inativo deveria continuar preservado no banco."
        );

        System.out.println(
            "OK: listagem geral preserva leitores ativos e inativos."
        );

        System.out.println(
            "OK: listagem de ativos exclui leitores inativos."
        );

        System.out.println(
            "OK: registro inativo continua consultável por ID."
        );
    }

    private static boolean contemId(
            List<Leitor> leitores,
            int id
    ) {
        for (Leitor leitor : leitores) {
            if (leitor.getId() == id) {
                return true;
            }
        }

        return false;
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
