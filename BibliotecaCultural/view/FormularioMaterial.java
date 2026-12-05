package view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class FormularioMaterial extends Dialog<ButtonType> {
    private final ComboBox<String> tipo = new ComboBox<>();
    private final TextField id = new TextField();
    private final TextField titulo = new TextField();
    private final TextField autor = new TextField();
    private final TextField ano = new TextField();
    private final TextField textoExtra = new TextField();
    private final TextField numeroExtra = new TextField();
    private final Label labelTexto = new Label("ISBN");
    private final Label labelNumero = new Label("Páginas");

    public FormularioMaterial() {
        setTitle("Theoria — Material");
        tipo.getItems().addAll("Livro", "Mangá", "HQ");
        tipo.setValue("Livro");
        tipo.setOnAction(e -> atualizarCampos());
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(14);
        grid.setVgap(12);
        grid.addRow(0, new Label("Categoria"), tipo);
        grid.addRow(1, new Label("ID"), id);
        grid.addRow(2, new Label("Título"), titulo);
        grid.addRow(3, new Label("Autor"), autor);
        grid.addRow(4, new Label("Ano"), ano);
        grid.addRow(5, labelTexto, textoExtra);
        grid.addRow(6, labelNumero, numeroExtra);
        titulo.setPrefWidth(280);
        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button salvar = (Button) getDialogPane().lookupButton(ButtonType.OK);
        salvar.setText("Salvar");
        salvar.setStyle(EstiloVisual.botaoPrincipal("").getStyle());
        ((Button) getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Cancelar");
        // Mantém o formulário aberto se a validação falhar.
        salvar.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            try { validar(); }
            catch (IllegalArgumentException ex) {
                e.consume();
                new Alert(Alert.AlertType.WARNING, ex.getMessage()).showAndWait();
            }
        });
    }

    private void atualizarCampos() {
        boolean livro = "Livro".equals(getTipo());
        labelTexto.setText(livro ? "ISBN" : "Editora");
        labelNumero.setText(livro ? "Páginas" : "Volume");
    }

    public void preencher(int codigo, String categoria, String nome, String escritor,
                          int publicacao, String extra, int quantidade) {
        tipo.setValue(categoria);
        atualizarCampos();
        id.setText(String.valueOf(codigo));
        titulo.setText(nome);
        autor.setText(escritor);
        ano.setText(String.valueOf(publicacao));
        textoExtra.setText(extra);
        numeroExtra.setText(String.valueOf(quantidade));
        id.setEditable(false);
        tipo.setDisable(true);
    }

    private int numeroPositivo(TextField campo, String nome) {
        try {
            int n = Integer.parseInt(campo.getText().trim());
            if (n > 0) return n;
        } catch (NumberFormatException e) { /* mensagem abaixo */ }
        throw new IllegalArgumentException(nome + " deve ser um número inteiro positivo.");
    }

    public String getTipo() { return tipo.getValue(); }
    public int getId() { return numeroPositivo(id, "ID"); }
    public String getTitulo() { return titulo.getText().trim(); }
    public String getAutor() { return autor.getText().trim(); }
    public int getAno() { return numeroPositivo(ano, "Ano"); }
    public String getTextoExtra() { return textoExtra.getText().trim(); }
    public int getNumeroExtra() { return numeroPositivo(numeroExtra, "Páginas ou volume"); }

    public void validar() {
        getId(); getAno(); getNumeroExtra();
        if (getTitulo().isEmpty() || getAutor().isEmpty() || getTextoExtra().isEmpty()) {
            throw new IllegalArgumentException("Preencha todos os campos.");
        }
        if (getAno() > java.time.Year.now().getValue()) {
            throw new IllegalArgumentException("O ano de publicação não pode estar no futuro.");
        }
    }
}
