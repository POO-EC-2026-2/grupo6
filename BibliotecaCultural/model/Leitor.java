
package model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

/**
 * Representa um leitor cadastrado na biblioteca.
 */
@DatabaseTable(tableName = "leitor")
public class Leitor {

    @DatabaseField(generatedId = true, columnName = "id")
    private int id;

    @DatabaseField(canBeNull = false, columnName = "nome")
    private String nome;

    @DatabaseField(
        canBeNull = false,
        unique = true,
        columnName = "email"
    )
    private String email;

    @DatabaseField(canBeNull = false, columnName = "ativo")
    private boolean ativo;

    /**
     * Construtor sem argumentos exigido pelo ORMLite.
     */
    protected Leitor() {
    }

    /**
     * Construtor para cadastrar um novo leitor.
     */
    public Leitor(String nome, String email) {
        setNome(nome);
        setEmail(email);
        this.ativo = true;
    }

    /**
     * Construtor para reconstrução de registros persistidos.
     */
    public Leitor(int id, String nome, String email, boolean ativo) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "ID do leitor deve ser positivo."
            );
        }

        this.id = id;
        setNome(nome);
        setEmail(email);
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Nome do leitor é obrigatório."
            );
        }

        this.nome = nome.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "E-mail do leitor é obrigatório."
            );
        }

        String emailNormalizado = email.trim();

        if (!emailNormalizado.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        )) {
            throw new IllegalArgumentException(
                "E-mail inválido."
            );
        }

        this.email = emailNormalizado.toLowerCase();
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
