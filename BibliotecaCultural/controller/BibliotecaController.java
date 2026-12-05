package controller;

import java.util.ArrayList;
import model.*;

public class BibliotecaController {
    private final Acervo acervo = new Acervo();
    public String cadastrarLivro(int id, String titulo, String autor, int ano, String isbn, int paginas) {
        acervo.adicionarItem(new Livro(id, titulo, autor, ano, isbn, paginas));
        return "Livro cadastrado com sucesso!";
    }
    public String cadastrarMangaHQ(int id, String titulo, String autor, int ano, int volume, String editora, String tipo) {
        acervo.adicionarItem(new MangaHQs(id, titulo, autor, ano, volume, editora, tipo));
        return "Material cadastrado com sucesso!";
    }
    public ArrayList<ItemAcervo> consultarAcervo() { return acervo.listarTodos(); }
    public ArrayList<ItemAcervo> pesquisarMaterial(String termo) { return acervo.buscarPorTitulo(termo); }
    public boolean atualizarMaterial(ItemAcervo item) { return acervo.atualizarItem(item); }
    public boolean removerMaterial(int id) { return acervo.removerItem(id); }
    public int calcularPrazo(int id) {
        ItemAcervo item = acervo.buscarPorId(id);
        if (item == null) throw new IllegalArgumentException("Material não encontrado.");
        return item.calcularPrazoDevolucao();
    }
}
