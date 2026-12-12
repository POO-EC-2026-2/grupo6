package persistence;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

/**
 * Registro de persistência dos dados específicos
 * de mangás e histórias em quadrinhos.
 *
 * A chave material_id também é chave estrangeira
 * para a tabela principal material.
 */
@DatabaseTable(tableName = "manga_hq")
public class MangaHQRegistro {

    @DatabaseField(
        columnName = "material_id",
        id = true,
        columnDefinition = "INTEGER REFERENCES material(id)"
    )
    private int materialId;

    @DatabaseField(
        canBeNull = false,
        columnName = "volume"
    )
    private int volume;

    @DatabaseField(
        canBeNull = false,
        columnName = "editora"
    )
    private String editora;

    @DatabaseField(
        canBeNull = false,
        columnName = "tipo"
    )
    private String tipo;

    /**
     * Construtor exigido pelo ORMLite.
     */
    protected MangaHQRegistro() {
    }

    /**
     * Construtor para novos registros.
     */
    public MangaHQRegistro(
            MaterialRegistro material,
            int volume,
            String editora,
            String tipo
    ) {
        setMaterial(material);
        setVolume(volume);
        setEditora(editora);
        setTipo(tipo);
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

    public void setMaterial(MaterialRegistro material) {
        if (material == null || material.getId() <= 0) {
            throw new IllegalArgumentException(
                "Material persistido e obrigatorio."
            );
        }

        this.materialId = material.getId();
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
        if (editora == null || editora.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Editora é obrigatória."
            );
        }

        this.editora = editora.trim();
    }

    public void setTipo(String tipo) {
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Tipo é obrigatório."
            );
        }

        String valor = tipo.trim();

        if (!valor.equalsIgnoreCase("Mangá")
                && !valor.equalsIgnoreCase("HQ")) {
            throw new IllegalArgumentException(
                "Tipo deve ser Mangá ou HQ."
            );
        }

        this.tipo = valor;
    }
}
