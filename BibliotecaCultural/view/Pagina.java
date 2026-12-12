
package view;

public enum Pagina {

    VISAO_GERAL("Visão geral"),
    ESTANTE("Estante"),
    ACERVO("Meu acervo"),
    CADASTRO("Cadastrar"),
    LEITORES("Leitores"),
    EMPRESTIMOS("Empréstimos"),
    RESERVAS("Reservas"),
    HISTORICO("Histórico"),
    CONFIGURACOES("Configurações"),
    SOBRE("Sobre");

    private final String titulo;

    Pagina(String titulo) {
        this.titulo = titulo;
    }

    public String getTitulo() {
        return titulo;
    }
}
