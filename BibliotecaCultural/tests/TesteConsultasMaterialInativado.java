
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import model.ItemAcervo;
import model.Livro;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;

import service.acervo.AcervoService;

public class TesteConsultasMaterialInativado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-consultas-inativado-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService acervo = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarConsultas(acervo);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE CONSULTA DE MATERIAL INATIVADO PASSARAM!"
        );
    }

    private static void testarConsultas(
            AcervoService acervo
    ) {

        Livro livroInativado = new Livro(
            "Livro Consultas Inativado",
            "Autor Inativado",
            2024,
            "9780000000981",
            250
        );

        Livro livroAtivo = new Livro(
            "Livro Consultas Ativo",
            "Autor Ativo",
            2025,
            "9780000000982",
            300
        );

        ItemAcervo inativado =
            acervo.cadastrar(livroInativado);

        ItemAcervo ativo =
            acervo.cadastrar(livroAtivo);

        verificar(
            inativado.isAtivo(),
            "O primeiro material deveria começar ativo."
        );

        verificar(
            ativo.isAtivo(),
            "O segundo material deveria começar ativo."
        );

        verificar(
            acervo.inativar(inativado.getId()),
            "A inativação deveria ser realizada."
        );

        verificar(
            !acervo.buscarPorId(inativado.getId())
                .orElseThrow(() ->
                    new AssertionError(
                        "O material deveria continuar consultável."
                    )
                ).isAtivo(),
            "O material consultado deveria continuar inativo."
        );

        Optional<ItemAcervo> consultaPorId =
            acervo.buscarPorId(inativado.getId());

        verificar(
            consultaPorId.isPresent(),
            "O material inativado deveria permanecer no banco."
        );

        verificar(
            "Livro Consultas Inativado".equals(
                consultaPorId.get().getTitulo()
            ),
            "O título deveria ser preservado."
        );

        List<ItemAcervo> todos = acervo.listarTodos();

        verificar(
            todos.size() == 2,
            "A listagem geral deveria conter os dois materiais."
        );

        verificar(
            contemId(todos, inativado.getId()),
            "A listagem geral deveria incluir o material inativado."
        );

        verificar(
            contemId(todos, ativo.getId()),
            "A listagem geral deveria incluir o material ativo."
        );

        List<ItemAcervo> ativos = acervo.listarAtivos();

        verificar(
            ativos.size() == 1,
            "A listagem de ativos deveria conter somente um material."
        );

        verificar(
            contemId(ativos, ativo.getId()),
            "O material ativo deveria aparecer na listagem."
        );

        verificar(
            !contemId(ativos, inativado.getId()),
            "O material inativado não deveria aparecer na listagem de ativos."
        );

        List<ItemAcervo> disponiveis =
            acervo.listarDisponiveis();

        verificar(
            disponiveis.size() == 1,
            "A listagem de disponíveis deveria conter somente um material."
        );

        verificar(
            contemId(disponiveis, ativo.getId()),
            "O material ativo deveria aparecer entre os disponíveis."
        );

        verificar(
            !contemId(disponiveis, inativado.getId()),
            "O material inativado não deveria aparecer entre os disponíveis."
        );

        List<ItemAcervo> pesquisa =
            acervo.buscarPorTitulo("Livro Consultas Inativado");

        verificar(
            contemId(pesquisa, inativado.getId()),
            "A pesquisa por título deveria localizar o material inativado."
        );

        verificar(
            !acervo.buscarPorId(inativado.getId())
                .get().isDisponivel(),
            "O material inativado não deveria estar disponível."
        );

        System.out.println(
            "OK: material inativado continua consultável por ID."
        );

        System.out.println(
            "OK: listagem geral preserva materiais inativados."
        );

        System.out.println(
            "OK: listagem de ativos exclui materiais inativados."
        );

        System.out.println(
            "OK: listagem de disponíveis exclui materiais inativados."
        );

        System.out.println(
            "OK: pesquisa por título encontra material inativado."
        );

        System.out.println(
            "OK: material inativado permanece indisponível."
        );
    }

    private static boolean contemId(
            List<ItemAcervo> materiais,
            int id
    ) {
        for (ItemAcervo material : materiais) {
            if (material.getId() == id) {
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
