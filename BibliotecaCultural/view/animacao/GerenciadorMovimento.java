package view.animacao;

public final class GerenciadorMovimento {

    private static boolean ativo = true;

    private GerenciadorMovimento() {
    }

    public static boolean isAtivo() {
        return ativo;
    }

    public static void definirAtivo(boolean valor) {
        ativo = valor;
    }
}
