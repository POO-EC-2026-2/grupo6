
package controller;

import java.util.ArrayList;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

import service.acervo.AcervoService;

/**
 * Controller responsável pelas operações do catálogo.
 *
 * Encaminha as solicitações para o AcervoService,
 * mantendo as regras de negócio fora da camada de controle.
 */
public class CatalogoController {

    private final AcervoService acervoService;

    public CatalogoController(AcervoService acervoService) {

        if (acervoService == null) {
            throw new IllegalArgumentException(
                "O serviço do acervo é obrigatório."
            );
        }

        this.acervoService = acervoService;
    }

    /**
     * Cadastra um livro.
     *
     * O parâmetro ID é mantido por compatibilidade com
     * a interface antiga. A persistência gera o ID definitivo.
     */
    public String cadastrarLivro(
            int id,
            String titulo,
            String autor,
            int ano,
            String isbn,
            int paginas
    ) {

        Livro livro = new Livro(
            titulo,
            autor,
            ano,
            isbn,
            paginas
        );

        acervoService.cadastrar(livro);

        return "Livro cadastrado com sucesso!";
    }

    /**
     * Cadastra um mangá ou uma HQ.
     *
     * O parâmetro ID é mantido por compatibilidade com
     * a interface antiga. A persistência gera o ID definitivo.
     */
    public String cadastrarMangaHQ(
            int id,
            String titulo,
            String autor,
            int ano,
            int volume,
            String editora,
            String tipo
    ) {

        MangaHQs mangaHQ = new MangaHQs(
            titulo,
            autor,
            ano,
            volume,
            editora,
            tipo
        );

        acervoService.cadastrar(mangaHQ);

        return "Material cadastrado com sucesso!";
    }

    /**
     * Consulta todos os materiais cadastrados.
     */
    public ArrayList<ItemAcervo> consultarAcervo() {
        return new ArrayList<>(
            acervoService.listarTodos()
        );
    }

    /**
     * Pesquisa materiais pelo título.
     */
    public ArrayList<ItemAcervo> pesquisarMaterial(String termo) {
        return new ArrayList<>(
            acervoService.buscarPorTitulo(termo)
        );
    }

    /**
     * Atualiza os dados de um material.
     */
    public boolean atualizarMaterial(ItemAcervo item) {
        return acervoService.atualizar(item);
    }

    /**
     * Inativa um material, preservando seu histórico.
     */
    public boolean removerMaterial(int id) {
        return acervoService.inativar(id);
    }

    /**
     * Calcula o prazo de empréstimo conforme o tipo
     * concreto do material.
     */
    public int calcularPrazo(int id) {

        ItemAcervo material = acervoService.buscarPorId(id)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Material não encontrado."
                )
            );

        return material.calcularPrazoDevolucao();
    }
}
