
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import exception.RegraNegocioException;
import model.Leitor;
import persistence.ConexaoBanco;
import repository.LeitorRepositoryORMLite;
import service.leitor.LeitorService;

/**
 * Testa a integração do LeitorService com SQLite e ORMLite.
 */
public class TesteLeitorService {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-leitor-teste-",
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

                testarCadastro(service);
                testarConsultas(service);
                testarAtualizacao(service);
                testarEmailsDuplicados(service);
                testarInativacao(service);
            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DE LEITOR FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarCadastro(LeitorService service) {

        Leitor primeiro = service.cadastrar(
            "Ana Silva",
            "ana@email.com"
        );

        Leitor segundo = service.cadastrar(
            "Carlos Souza",
            "carlos@email.com"
        );

        verificar(
            primeiro.getId() > 0,
            "O ID do primeiro leitor deve ser gerado pelo banco."
        );

        verificar(
            segundo.getId() > 0,
            "O ID do segundo leitor deve ser gerado pelo banco."
        );

        verificar(
            primeiro.getId() != segundo.getId(),
            "Os leitores devem possuir IDs diferentes."
        );

        verificar(
            primeiro.isAtivo() && segundo.isAtivo(),
            "Os leitores devem ser cadastrados como ativos."
        );

        System.out.println("OK: cadastro de leitores.");
    }

    private static void testarConsultas(LeitorService service) {

        List<Leitor> todos = service.listarTodos();

        verificar(
            todos.size() == 2,
            "Deveriam existir dois leitores cadastrados."
        );

        List<Leitor> ativos = service.listarAtivos();

        verificar(
            ativos.size() == 2,
            "Deveriam existir dois leitores ativos."
        );

        Optional<Leitor> encontradoPorEmail =
            service.buscarPorEmail("ANA@EMAIL.COM");

        verificar(
            encontradoPorEmail.isPresent(),
            "A busca por e-mail deveria ignorar maiúsculas."
        );

        verificar(
            "Ana Silva".equals(
                encontradoPorEmail.get().getNome()
            ),
            "O leitor encontrado deveria ser Ana Silva."
        );

        Optional<Leitor> encontradoPorId =
            service.buscarPorId(encontradoPorEmail.get().getId());

        verificar(
            encontradoPorId.isPresent(),
            "O leitor deveria ser encontrado pelo ID."
        );

        Optional<Leitor> inexistente =
            service.buscarPorEmail("inexistente@email.com");

        verificar(
            !inexistente.isPresent(),
            "Um e-mail inexistente não deveria retornar leitor."
        );

        System.out.println("OK: consultas de leitores.");
    }

    private static void testarAtualizacao(LeitorService service) {

        Leitor leitor = service.buscarPorEmail("ana@email.com")
            .orElseThrow(() ->
                new AssertionError("Ana não foi encontrada.")
            );

        leitor.setNome("Ana Silva Atualizada");
        leitor.setEmail("ana.atualizada@email.com");

        boolean atualizado = service.atualizar(leitor);

        verificar(
            atualizado,
            "A atualização deveria ser concluída."
        );

        Leitor atualizadoNoBanco =
            service.buscarPorId(leitor.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "Leitor atualizado não foi encontrado."
                    )
                );

        verificar(
            "Ana Silva Atualizada".equals(
                atualizadoNoBanco.getNome()
            ),
            "O novo nome não foi persistido."
        );

        verificar(
            "ana.atualizada@email.com".equals(
                atualizadoNoBanco.getEmail()
            ),
            "O novo e-mail não foi persistido."
        );

        System.out.println("OK: atualização de leitores.");
    }

    private static void testarEmailsDuplicados(
            LeitorService service
    ) {

        boolean cadastroBloqueado = false;

        try {
            service.cadastrar(
                "Outra Ana",
                "carlos@email.com"
            );

        } catch (RegraNegocioException erro) {
            cadastroBloqueado = true;
        }

        verificar(
            cadastroBloqueado,
            "O cadastro com e-mail duplicado deveria ser bloqueado."
        );

        Leitor carlos = service.buscarPorEmail("carlos@email.com")
            .orElseThrow(() ->
                new AssertionError("Carlos não foi encontrado.")
            );

        boolean atualizacaoBloqueada = false;

        try {
            Leitor tentativa = new Leitor(
                carlos.getId() + 100,
                "Outro Leitor",
                "carlos@email.com",
                true
            );

            service.atualizar(tentativa);

        } catch (RegraNegocioException erro) {
            atualizacaoBloqueada = true;
        }

        verificar(
            atualizacaoBloqueada,
            "A atualização com e-mail de outro leitor deveria ser bloqueada."
        );

        verificar(
            service.listarTodos().size() == 2,
            "O cadastro duplicado não deveria criar outro leitor."
        );

        System.out.println(
            "OK: bloqueio de e-mails duplicados."
        );
    }

    private static void testarInativacao(LeitorService service) {

        Leitor ana = service.buscarPorEmail(
            "ana.atualizada@email.com"
        ).orElseThrow(() ->
            new AssertionError("Ana não foi encontrada.")
        );

        boolean inativado = service.inativar(ana.getId());

        verificar(
            inativado,
            "A inativação deveria ser concluída."
        );

        Leitor leitorPreservado =
            service.buscarPorId(ana.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "O leitor inativado não deveria ser apagado."
                    )
                );

        verificar(
            !leitorPreservado.isAtivo(),
            "O leitor deveria estar inativo."
        );

        verificar(
            service.listarTodos().size() == 2,
            "O histórico dos leitores deveria ser preservado."
        );

        verificar(
            service.listarAtivos().size() == 1,
            "Deveria existir somente um leitor ativo."
        );

        verificar(
            !service.inativar(ana.getId()),
            "Uma segunda inativação deveria retornar false."
        );

        System.out.println(
            "OK: inativação lógica e preservação do registro."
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
