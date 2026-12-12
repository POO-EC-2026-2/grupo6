
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import controller.LeitorController;

import model.Leitor;

import persistence.ConexaoBanco;

import repository.LeitorRepositoryORMLite;

import service.leitor.LeitorService;

public class TesteLeitorController {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-leitor-controller-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                LeitorRepositoryORMLite repositorio =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                LeitorService service = new LeitorService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                LeitorController controller =
                    new LeitorController(service);

                testarCadastro(controller);
                testarConsultas(controller);
                testarAtualizacao(controller);
                testarInativacao(controller);
                testarConstrutor();

            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DO LEITORCONTROLLER "
                + "FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarCadastro(
            LeitorController controller
    ) {

        Leitor leitor = controller.cadastrar(
            "Ana Silva",
            "ana.controller@email.com"
        );

        verificar(
            leitor.getId() > 0,
            "O leitor deve receber ID gerado pelo banco."
        );

        verificar(
            leitor.isAtivo(),
            "O leitor deve ser cadastrado como ativo."
        );

        System.out.println("OK: cadastro de leitores.");
    }

    private static void testarConsultas(
            LeitorController controller
    ) {

        Leitor leitor = controller.buscarPorEmail(
            "ANA.CONTROLLER@EMAIL.COM"
        ).orElseThrow(() ->
            new AssertionError(
                "O leitor deveria ser encontrado pelo e-mail."
            )
        );

        verificar(
            controller.buscarPorId(leitor.getId()).isPresent(),
            "O leitor deveria ser encontrado pelo ID."
        );

        List<Leitor> todos = controller.listarTodos();

        verificar(
            todos.size() == 1,
            "A consulta geral deveria retornar um leitor."
        );

        verificar(
            controller.listarAtivos().size() == 1,
            "Deveria existir um leitor ativo."
        );

        verificar(
            !controller.buscarPorEmail(
                "inexistente@email.com"
            ).isPresent(),
            "E-mail inexistente não deveria retornar leitor."
        );

        System.out.println("OK: consultas de leitores.");
    }

    private static void testarAtualizacao(
            LeitorController controller
    ) {

        Leitor leitor = controller.listarTodos().get(0);

        leitor.setNome("Ana Silva Atualizada");
        leitor.setEmail("ana.atualizada.controller@email.com");

        verificar(
            controller.atualizar(leitor),
            "O controller deveria atualizar o leitor."
        );

        Leitor atualizado = controller.buscarPorId(
            leitor.getId()
        ).orElseThrow(() ->
            new AssertionError(
                "O leitor atualizado deveria ser encontrado."
            )
        );

        verificar(
            "Ana Silva Atualizada".equals(atualizado.getNome()),
            "O novo nome deveria estar persistido."
        );

        verificar(
            "ana.atualizada.controller@email.com".equals(
                atualizado.getEmail()
            ),
            "O novo e-mail deveria estar persistido."
        );

        System.out.println("OK: atualização de leitores.");
    }

    private static void testarInativacao(
            LeitorController controller
    ) {

        Leitor leitor = controller.listarTodos().get(0);

        verificar(
            controller.inativar(leitor.getId()),
            "O controller deveria inativar o leitor."
        );

        Leitor preservado = controller.buscarPorId(
            leitor.getId()
        ).orElseThrow(() ->
            new AssertionError(
                "O leitor inativado deve permanecer no histórico."
            )
        );

        verificar(
            !preservado.isAtivo(),
            "O leitor deveria estar inativo."
        );

        verificar(
            controller.listarTodos().size() == 1,
            "O registro do leitor não deve ser apagado."
        );

        verificar(
            controller.listarAtivos().isEmpty(),
            "Não deveria restar leitor ativo."
        );

        verificar(
            !controller.inativar(leitor.getId()),
            "Uma segunda inativação deveria retornar false."
        );

        System.out.println(
            "OK: inativação lógica e preservação do registro."
        );
    }

    private static void testarConstrutor() {

        boolean bloqueado = false;

        try {
            new LeitorController(null);
        } catch (IllegalArgumentException erro) {
            bloqueado = true;
        }

        verificar(
            bloqueado,
            "O controller deve rejeitar serviço nulo."
        );

        System.out.println(
            "OK: validação da dependência do controller."
        );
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
