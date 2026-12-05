package model;

import java.util.ArrayList;
import java.util.Locale;

public class Acervo {
    private final ArrayList<ItemAcervo> itens = new ArrayList<>();
    public boolean adicionar(ItemAcervo item) {
        if (item == null || buscarPorId(item.getId()) != null) return false;
        itens.add(item);
        return true;
    }
    public void adicionarItem(ItemAcervo item) {
        if (!adicionar(item)) throw new IllegalArgumentException("Material inválido ou ID duplicado.");
    }
    public ArrayList<ItemAcervo> listarTodos() { return new ArrayList<>(itens); }
    public ItemAcervo buscarPorId(int id) {
        for (ItemAcervo item : itens) if (item.getId() == id) return item;
        return null;
    }
    public ArrayList<ItemAcervo> buscarPorTitulo(String titulo) {
        ArrayList<ItemAcervo> resultado = new ArrayList<>();
        String termo = titulo.trim().toLowerCase(Locale.ROOT);
        for (ItemAcervo item : itens)
            if (item.getTitulo().toLowerCase(Locale.ROOT).contains(termo)) resultado.add(item);
        return resultado;
    }
    public boolean atualizarItem(ItemAcervo item) {
        if (item == null) return false;
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getId() == item.getId()) {
                itens.set(i, item);
                return true;
            }
        }
        return false;
    }
    public boolean removerItem(int id) { return itens.removeIf(item -> item.getId() == id); }
}
