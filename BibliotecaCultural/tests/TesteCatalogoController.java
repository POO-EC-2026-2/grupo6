
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import controller.CatalogoController;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;

import service.acervo.AcervoService;

public class TesteCatalogoController {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivoTemporario = Files.createTempFile(
            "theoria-catalogo-controller-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivoTemporario.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService service = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                CatalogoController controller =
                    new CatalogoController(service);

                testarCadastro(controller);
                testarConsultas(controller);
                testarAtualizacao(controller);
                testarPrazos(controller);
                testarInativacao(controller);
                testarConstrutor();

            }

            System.out.println();
            System.out.println(
                "TODOS OS TESTES DO CATALOGOCONTROLLER "
                + "FORAM CONCLUIDOS!"
            );

        } finally {
            Files.deleteIfExists(arquivoTemporario);
        }
    }

    private static void testarCadastro(
            CatalogoController controller
    ) {

        String mensagemLivro = controller.cadastrarLivro(
            999,
            "Clean Code",
            "Robert C. Martin",
            2008,
            "9780132350884",
            464
        );

        verificar(
            "Livro cadastrado com sucesso!".equals(mensagemLivro),
            "A mensagem de cadastro do livro está incorreta."
        );

        String mensagemManga = controller.cadastrarMangaHQ(
            999,
            "One Piece",
            "Eiichiro Oda",
            1997,
            1,
            "Shueisha",
            "Mangá"
        );

        verificar(
            "Material cadastrado com sucesso!".equals(mensagemManga),
            "A mensagem de cadastro do mangá está incorreta."
        );

        ArrayList<ItemAcervo> materiais =
            controller.consultarAcervo();

        verificar(
            materiais.size() == 2,
            "Deveriam existir dois materiais cadastrados."
        );

        verificar(
            materiais.get(0).getId() > 0
                && materiais.get(1).getId() > 0,
            "Os IDs devem ser gerados pela persistência."
        );

        verificar(
            materiais.get(0).getId() != 999
                && materiais.get(1).getId() != 999,
            "O ID informado pelo frontend não deve sobrescrever "
            + "o ID gerado pelo banco."
        );

        System.out.println(
            "OK: cadastro de livros e mangás."
        );
    }

    private static void testarConsultas(
            CatalogoController controller
    ) {

        ArrayList<ItemAcervo> todos =
            controller.consultarAcervo();

        verificar(
            todos.size() == 2,
            "A consulta geral deveria retornar dois materiais."
        );

        ArrayList<ItemAcervo> resultado =
            controller.pesquisarMaterial("Clean Code");

        verificar(
            resultado.size() == 1,
            "A pesquisa deveria encontrar o livro."
        );

        verificar(
            resultado.get(0) instanceof Livro,
            "O resultado da pesquisa deveria ser um Livro."
        );

        ArrayList<ItemAcervo> mangaEncontrado =
            controller.pesquisarMaterial("One Piece");

        verificar(
            mangaEncontrado.size() == 1,
            "A pesquisa deveria encontrar o mangá."
        );

        verificar(
            mangaEncontrado.get(0) instanceof MangaHQs,
            "O resultado da pesquisa deveria ser um MangaHQs."
        );

        System.out.println(
            "OK: consulta geral e pesquisa por título."
        );
    }

    private static void testarAtualizacao(
            CatalogoController controller
    ) {

        ItemAcervo material = controller.pesquisarMaterial(
            "Clean Code"
        ).get(0);

        material.setTitulo("Clean Code - Edição revisada");

        boolean atualizado =
            controller.atualizarMaterial(material);

        verificar(
            atualizado,
            "O controller deveria atualizar o material."
        );

        ArrayList<ItemAcervo> resultado =
            controller.pesquisarMaterial(
                "Clean Code - Edição revisada"
            );

        verificar(
            resultado.size() == 1,
            "O título atualizado deveria ser encontrado."
        );

        System.out.println(
            "OK: atualização de materiais."
        );
    }

    private static void testarPrazos(
            CatalogoController controller
    ) {

        ItemAcervo livro = controller.pesquisarMaterial(
            "Clean Code - Edição revisada"
        ).get(0);

        ItemAcervo manga = controller.pesquisarMaterial(
            "One Piece"
        ).get(0);

        verificar(
            controller.calcularPrazo(livro.getId()) == 14,
            "O prazo de empréstimo do livro deve ser 14 dias."
        );

        verificar(
            controller.calcularPrazo(manga.getId()) == 7,
            "O prazo de empréstimo do mangá deve ser 7 dias."
        );

        boolean materialInexistenteBloqueado = false;

        try {
            controller.calcularPrazo(999999);
        } catch (IllegalArgumentException erro) {
            materialInexistenteBloqueado = true;
        }

        verificar(
            materialInexistenteBloqueado,
            "O cálculo de prazo deve rejeitar materiais inexistentes."
        );

        System.out.println(
            "OK: cálculo de prazos e validação de material inexistente."
        );
    }

    private static void testarInativacao(
            CatalogoController controller
    ) {

        ItemAcervo livro = controller.pesquisarMaterial(
            "Clean Code - Edição revisada"
        ).get(0);

        int idLivro = livro.getId();

        boolean removido = controller.removerMaterial(idLivro);

        verificar(
            removido,
            "O controller deveria inativar o material."
        );

        ItemAcervo preservado = null;

        for (ItemAcervo item : controller.consultarAcervo()) {
            if (item.getId() == idLivro) {
                preservado = item;
                break;
            }
        }

        verificar(
            preservado != null,
            "O material inativado deve permanecer no histórico."
        );

        verificar(
            !preservado.isAtivo(),
            "O material deveria estar inativo."
        );

        verificar(
            !preservado.isDisponivel(),
            "O material inativado não deve estar disponível."
        );

        verificar(
            controller.consultarAcervo().size() == 2,
            "A inativação não deve excluir fisicamente o material."
        );

        System.out.println(
            "OK: inativação lógica e preservação do histórico."
        );
    }

    private static void testarConstrutor() {

        boolean servicoNuloBloqueado = false;

        try {
            new CatalogoController(null);
        } catch (IllegalArgumentException erro) {
            servicoNuloBloqueado = true;
        }

        verificar(
            servicoNuloBloqueado,
            "O controller deve rejeitar um serviço nulo."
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
