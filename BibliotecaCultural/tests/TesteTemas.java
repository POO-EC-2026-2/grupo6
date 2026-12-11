package tests;

import view.tema.TemaVisual;
import view.tema.GerenciadorTema;

public class TesteTemas {

    private static int total;

    private static void conferir(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError(descricao);
        }

        total++;
        System.out.println("[OK] " + descricao);
    }

    public static void main(String[] args) {
        total = 0;

        try {
            conferir(TemaVisual.values().length == 6, "Seis temas disponíveis");

            for (TemaVisual tema : TemaVisual.values()) {
                String[] cores = {
                    tema.getMenu(), tema.getFundo(), tema.getPainel(),
                    tema.getDestaque(), tema.getTexto(), tema.getSecundario()
                };

                boolean validas = true;

                for (String cor : cores) {
                    if (cor == null || !cor.matches("#[0-9A-Fa-f]{6}")) {
                        validas = false;
                    }
                }

                conferir(validas, "Paleta válida: " + tema.getNome());

                GerenciadorTema.selecionarTema(tema);

                conferir(GerenciadorTema.getTemaAtual() == tema, "Seleção: " + tema.getNome());
            }

            GerenciadorTema.restaurarPadrao();

            conferir(GerenciadorTema.getTemaAtual() == TemaVisual.FOREST_ACRYLIC, "Restauração do tema padrão");

            System.out.println("--------------------------");
            System.out.println(total + " testes aprovados.");

        } finally {
            GerenciadorTema.restaurarPadrao();
        }
    }
}