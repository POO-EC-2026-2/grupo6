package model;

public class MangaHQs extends ItemAcervo {
    private int volume;
    private String editora;
    private String tipo;
    public MangaHQs(int id, String titulo, String autor, int ano, int volume, String editora, String tipo) {
        super(id, titulo, autor, ano);
        setVolume(volume);
        setEditora(editora);
        setTipo(tipo);
    }
    public int getVolume() { return volume; }
    public String getEditora() { return editora; }
    public String getTipo() { return tipo; }
    public String getTipoMaterial() { return tipo; }
    public void setVolume(int valor) {
        if (valor <= 0) throw new IllegalArgumentException("Volume deve ser positivo.");
        volume = valor;
    }
    public void setEditora(String valor) { editora = textoObrigatorio(valor, "Editora"); }
    public void setTipo(String valor) {
        if (!"Mangá".equals(valor) && !"HQ".equals(valor))
            throw new IllegalArgumentException("Categoria inválida.");
        tipo = valor;
    }
    // Regra proposta para demonstração; precisa de aprovação da equipe.
    @Override public int calcularPrazoDevolucao() { return 7; }
}
