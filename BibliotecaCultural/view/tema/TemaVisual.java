package view.tema;

public enum TemaVisual {

    FOREST_ACRYLIC("Forest Acrylic", "#0C130F", "#141C18", "#202C24", "#B9CAA7", "#E8E9DC", "#A3B3A0"),
    MIDNIGHT_NOIR("Midnight Noir", "#0D0E13", "#15161D", "#22242C", "#9AA9CD", "#E7E8F0", "#A1A6B8"),
    ROYAL_PURPLE("Royal Purple", "#191122", "#251932", "#372747", "#C2A5D9", "#EEE3F7", "#BBA8C9"),
    OCEAN_BLUE("Ocean Blue", "#0C1C2A", "#122638", "#19394B", "#82C7DB", "#E0F1F5", "#93B8C6"),
    PARCHMENT_LIGHT("Parchment Light", "#E2D5BD", "#F1E9DA", "#FAF5EB", "#B99E73", "#443828", "#74634E"),
    CRIMSON_NOIR("Crimson Noir", "#1D1115", "#2D1920", "#40252D", "#D5A1A9", "#F2DFE4", "#BEA0AA");

    private final String nome;
    private final String menu;
    private final String fundo;
    private final String painel;
    private final String destaque;
    private final String texto;
    private final String secundario;

    TemaVisual(String nome, String menu, String fundo, String painel, String destaque, String texto, String secundario) {
        this.nome = nome;
        this.menu = menu;
        this.fundo = fundo;
        this.painel = painel;
        this.destaque = destaque;
        this.texto = texto;
        this.secundario = secundario;
    }

    public String getNome() {
        return nome;
    }

    public String getMenu() {
        return menu;
    }

    public String getFundo() {
        return fundo;
    }

    public String getPainel() {
        return painel;
    }

    public String getDestaque() {
        return destaque;
    }

    public String getTexto() {
        return texto;
    }

    public String getSecundario() {
        return secundario;
    }

    public boolean isClaro() {
        return this == PARCHMENT_LIGHT;
    }

    @Override
    public String toString() {
        return nome;
    }
}
