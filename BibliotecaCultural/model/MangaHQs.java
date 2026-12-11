

package model;

/**
 * Representa um mangá ou história em quadrinhos do acervo.
 */
public class MangaHQs extends ItemAcervo {

    private int volume;
    private String editora;
    private String tipo;

    /**
     * Construtor protegido para reconstrução.
     */
    protected MangaHQs() {
        super();
    }

    /**
     * Construtor principal para novos materiais.
     */
    public MangaHQs(
            String titulo,
            String autor,
            int ano,
            int volume,
            String editora,
            String tipo
    ) {
        super(titulo, autor, ano);
        setVolume(volume);
        setEditora(editora);
        setTipo(tipo);
    }

    /**
     * Construtor de compatibilidade.
     * O ID recebido não será utilizado como ID persistido.
     */
    public MangaHQs(
            int id,
            String titulo,
            String autor,
            int ano,
            int volume,
            String editora,
            String tipo
    ) {
        this(titulo, autor, ano, volume, editora, tipo);
    }

    /**
     * Construtor para reconstrução de um material persistido.
     */
    public MangaHQs(
            int id,
            String titulo,
            String autor,
            int ano,
            boolean disponivel,
            boolean ativo,
            String caminhoCapa,
            int volume,
            String editora,
            String tipo
    ) {
        super(
            id,
            titulo,
            autor,
            ano,
            disponivel,
            ativo,
            caminhoCapa
        );

        setVolume(volume);
        setEditora(editora);
        setTipo(tipo);
    }

    public int getVolume() {
        return volume;
    }

    public String getEditora() {
        return editora;
    }

    public String getTipo() {
        return tipo;
    }

    public String getTipoMaterial() {
        return tipo;
    }

    public void setVolume(int volume) {
        if (volume <= 0) {
            throw new IllegalArgumentException(
                "Volume deve ser positivo."
            );
        }

        this.volume = volume;
    }

    public void setEditora(String editora) {
        this.editora = textoObrigatorio(editora, "Editora");
    }

    public void setTipo(String tipo) {
        String valor = textoObrigatorio(tipo, "Tipo");

        if (!valor.equalsIgnoreCase("Mangá")
                && !valor.equalsIgnoreCase("HQ")) {
            throw new IllegalArgumentException(
                "Tipo deve ser Mangá ou HQ."
            );
        }

        this.tipo = valor;
    }

    /**
     * Mangás e HQs possuem prazo de empréstimo de 7 dias.
     */
    @Override
    public int calcularPrazoDevolucao() {
        return 7;
    }
}

