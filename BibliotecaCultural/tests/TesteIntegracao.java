package tests;

import controller.BibliotecaController;
import model.*;

public class TesteIntegracao {
    private static int total;
    private static void conferir(boolean ok, String nome) {
        if (!ok) throw new AssertionError(nome);
        total++;
        System.out.println("OK: " + nome);
    }
    private static void rejeitar(Runnable acao, String nome) {
        boolean rejeitou = false;
        try { acao.run(); } catch (IllegalArgumentException ex) { rejeitou = true; }
        conferir(rejeitou, nome);
    }
    public static void main(String[] args) {
        BibliotecaController c = new BibliotecaController();
        conferir(c.consultarAcervo().isEmpty(), "acervo começa vazio");
        c.cadastrarLivro(1, "Dom Casmurro", "Machado de Assis", 1899, "123", 256);
        c.cadastrarMangaHQ(2, "One Piece", "Eiichiro Oda", 1997, 1, "Panini", "Mangá");
        c.cadastrarMangaHQ(3, "Watchmen", "Alan Moore", 1986, 1, "DC", "HQ");
        conferir(c.consultarAcervo().size() == 3, "cadastro das três categorias");
        rejeitar(() -> c.cadastrarLivro(1, "Outro", "Autor", 2020, "123", 50), "ID duplicado rejeitado");
        rejeitar(() -> c.cadastrarLivro(4, "Outro", "Autor", 2020, "123", -1), "páginas negativas rejeitadas");
        rejeitar(() -> c.cadastrarMangaHQ(4, "Outro", "Autor", 2020, 1, "Editora", "Invalido"), "categoria inválida rejeitada");
        conferir(c.pesquisarMaterial("CASMURRO").size() == 1, "pesquisa por título sem distinção de caixa");
        conferir(c.calcularPrazo(1) == 14 && c.calcularPrazo(2) == 7 && c.calcularPrazo(3) == 7, "prazos polimórficos propostos");
        conferir(c.atualizarMaterial(new Livro(1, "Dom Casmurro - edição", "Machado de Assis", 1899, "123", 300)), "atualização por ID");
        conferir(((Livro)c.consultarAcervo().get(0)).getNumeroPaginas() == 300, "edição refletida no acervo");
        conferir(c.removerMaterial(2) && c.consultarAcervo().size() == 2, "remoção de material");
        conferir(!c.removerMaterial(99), "remoção inexistente rejeitada");
        rejeitar(() -> c.calcularPrazo(99), "prazo de ID inexistente rejeitado");
        c.consultarAcervo().clear();
        conferir(c.consultarAcervo().size() == 2, "lista retornada não permite apagar o acervo");
        System.out.println(total + " testes aprovados.");
    }
}
