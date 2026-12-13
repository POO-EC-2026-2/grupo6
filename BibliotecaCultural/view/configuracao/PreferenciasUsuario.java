package view.configuracao;

import java.util.prefs.Preferences;
import java.util.prefs.BackingStoreException;
import view.tema.TemaVisual;
import view.tema.GerenciadorTema;
import view.animacao.GerenciadorMovimento;

public final class PreferenciasUsuario {

    private static final String CAMINHO = "/ufg/poo/theoria";
    private static final String TEMA = "tema";
    private static final String ANIMACOES = "animacoes";

    private PreferenciasUsuario() {
    }

    public static void carregar() {
        try {
            Preferences preferencias = Preferences.userRoot().node(CAMINHO);

            String nomeTema = preferencias.get(TEMA, TemaVisual.FOREST_ACRYLIC.name());

            try {
                GerenciadorTema.selecionarTema(TemaVisual.valueOf(nomeTema));
            } catch (IllegalArgumentException ex) {
                GerenciadorTema.restaurarPadrao();
            }

            GerenciadorMovimento.definirAtivo(preferencias.getBoolean(ANIMACOES, true));

        } catch (RuntimeException ex) {
            GerenciadorTema.restaurarPadrao();
            GerenciadorMovimento.definirAtivo(true);

            System.err.println("Não foi possível carregar as preferências.");
        }
    }

    public static boolean salvar() {
        try {
            Preferences preferencias = Preferences.userRoot().node(CAMINHO);

            preferencias.put(TEMA, GerenciadorTema.getTemaAtual().name());
            preferencias.putBoolean(ANIMACOES, GerenciadorMovimento.isAtivo());

            preferencias.flush();

            return true;

        } catch (BackingStoreException | RuntimeException ex) {
            System.err.println("Não foi possível salvar as preferências.");

            return false;
        }
    }

    public static boolean restaurarPadrao() {
        GerenciadorTema.restaurarPadrao();
        GerenciadorMovimento.definirAtivo(true);

        return salvar();
    }
}
