
package model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "manga_hq")
public class MangaHQs extends ItemAcervo {

    @DatabaseField(
        id = true,
        canBeNull = false,
        columnName = "material_id"
    )
    private int materialId;

    @DatabaseField(canBeNull = false, columnName = "volume")
    private int volume;

    @DatabaseField(canBeNull = false, columnName = "editora")
    private String editora;

    @DatabaseField(canBeNull = false, columnName = "tipo")
    private String tipo;

    /**
     * Construtor sem argumentos exigido pelo ORMLite.
     */
    protected MangaHQs() {
        super();
    }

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
     * O ID recebido não será utilizado pelo banco.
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

    public int getMaterialId() {
        return materialId;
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

    public void setMaterialId(int materialId) {
        if (materialId <= 0) {
            throw new IllegalArgumentException(
                "ID do material deve ser positivo."
            );
        }

        this.materialId = materialId;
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
        String tipoNormalizado = textoObrigatorio(tipo, "Tipo");

        if (!tipoNormalizado.equalsIgnoreCase("Mangá")
                && !tipoNormalizado.equalsIgnoreCase("HQ")) {
            throw new IllegalArgumentException(
                "Tipo deve ser 'Mangá' ou 'HQ'."
            );
        }

        this.tipo = tipoNormalizado;
    }

    /**
     * Mangás e HQs possuem prazo de empréstimo de 7 dias.
     */
    @Override
    public int calcularPrazoDevolucao() {
        return 7;
    }
}
