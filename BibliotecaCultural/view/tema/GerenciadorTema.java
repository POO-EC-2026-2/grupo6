package view.tema;

import java.util.Objects;

public final class GerenciadorTema {

    private static TemaVisual temaAtual = TemaVisual.FOREST_ACRYLIC;

    private GerenciadorTema() {
    }

    public static TemaVisual getTemaAtual() {
        return temaAtual;
    }

    public static void selecionarTema(TemaVisual tema) {
        temaAtual = Objects.requireNonNull(tema, "Tema inválido.");
    }

    public static void restaurarPadrao() {
        temaAtual = TemaVisual.FOREST_ACRYLIC;
    }
}
