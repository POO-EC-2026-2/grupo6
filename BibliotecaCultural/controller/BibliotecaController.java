
package controller;

import java.util.ArrayList;

import model.ItemAcervo;

/**
 * Fachada principal da aplicação.
 *
 * Encaminha as operações do catálogo para o
 * CatalogoController, mantendo compatibilidade
 * com os métodos utilizados pela interface JavaFX.
 */
public class BibliotecaController {

    private final CatalogoController catalogoController;

    public BibliotecaController(
            CatalogoController catalogoController
    ) {

        if (catalogoController == null) {
            throw new IllegalArgumentException(
                "O CatalogoController é obrigatório."
            );
        }

        this.catalogoController = catalogoController;
    }

    public String cadastrarLivro(
            int id,
            String titulo,
            String autor,
            int ano,
            String isbn,
            int paginas
    ) {
        return catalogoController.cadastrarLivro(
            id, titulo, autor, ano, isbn, paginas
        );
    }

    public String cadastrarMangaHQ(
            int id,
            String titulo,
            String autor,
            int ano,
            int volume,
            String editora,
            String tipo
    ) {
        return catalogoController.cadastrarMangaHQ(
            id, titulo, autor, ano, volume, editora, tipo
        );
    }

    public ArrayList<ItemAcervo> consultarAcervo() {
        return catalogoController.consultarAcervo();
    }

    public ArrayList<ItemAcervo> pesquisarMaterial(String termo) {
        return catalogoController.pesquisarMaterial(termo);
    }

    public boolean atualizarMaterial(ItemAcervo item) {
        return catalogoController.atualizarMaterial(item);
    }

    public boolean removerMaterial(int id) {
        return catalogoController.removerMaterial(id);
    }

    public int calcularPrazo(int id) {
        return catalogoController.calcularPrazo(id);
    }
}
