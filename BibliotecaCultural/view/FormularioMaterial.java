package view;

import java.time.Year;
import service.catalogo.ResultadoObra;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import java.io.IOException;
import java.io.File;
import javafx.stage.FileChooser;
import javafx.scene.image.ImageView;
import service.capas.OpenLibraryService;
import javafx.scene.image.Image;
import service.catalogo.ResultadoEdicao;
import service.capas.ResultadoCapa;
import javafx.scene.control.*;
import javafx.scene.layout.*;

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
    private final Label ajudaTexto = EstiloVisual.texto("");
    private final Label ajudaNumero = EstiloVisual.texto("");
    private final Label erro = new Label();
    private final VBox painelCatalogo = new VBox(8);
    private final Label avisoCatalogo = EstiloVisual.texto("Pesquise uma obra para auxiliar no preenchimento.");
    private final Label avisoCapa = EstiloVisual.texto("Nenhuma capa selecionada para o cadastro.");

    private Image capaPendente;
    private ResultadoCapa resultadoCapaPendente;
    private final ImageView previaCapa = new ImageView();

    private Runnable aoSalvar = () -> {};

    public void definirAoSalvar(Runnable acao) {
        aoSalvar = java.util.Objects.requireNonNull(acao);
    }

    public FormularioMaterial() {
        setTitle("Theoria — Material");
        setResizable(true);
        DialogPane painel = getDialogPane();
        
        painel.setStyle(EstiloVisual.fundoGradiente() + "-fx-font-size: 13px;");
        painel.setPrefWidth(650);

        tipo.getItems().addAll("Livro", "Mangá", "HQ");
        tipo.setValue("Livro");
        tipo.setMaxWidth(Double.MAX_VALUE);
        tipo.setStyle("-fx-background-radius: 7; -fx-padding: 4px;");
        tipo.setOnAction(e -> {
            boolean mudouGrupo = "Livro".equals(getTipo())
            != "ISBN".equals(labelTexto.getText());
            if (mudouGrupo) {
                textoExtra.clear();
                numeroExtra.clear();
            }
            atualizarCampos();
            limparErro();
        });

        prepararCampo(id, "Ex.: 1");
        prepararCampo(titulo, "Ex.: Dom Casmurro");
        prepararCampo(autor, "Ex.: Machado de Assis");
        prepararCampo(ano, "Ex.: 1899");
        prepararCampo(textoExtra, "");
        prepararCampo(numeroExtra, "");

        
        titulo.textProperty().addListener((obs, anterior, atual) -> {
            if (anterior != null && !anterior.isBlank() && !anterior.equals(atual)) {
                limparCapaPendente();
            }
        });


        tipo.valueProperty().addListener((obs, anterior, atual) -> limparCapaPendente());

        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(13);
        ColumnConstraints esquerda = new ColumnConstraints();
        esquerda.setPercentWidth(50);
        esquerda.setHgrow(Priority.ALWAYS);
        ColumnConstraints direita = new ColumnConstraints();
        direita.setPercentWidth(50);
        direita.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(esquerda, direita);
        grid.add(campo(new Label("Categoria"), tipo, EstiloVisual.texto("Escolha o tipo de obra.")), 0, 0);
        grid.add(campo(new Label("ID"), id, EstiloVisual.texto("Código único do registro no acervo.")), 1, 0);
        grid.add(campo(new Label("Título"), titulo, EstiloVisual.texto("Nome da obra.")), 0, 1);
        grid.add(campo(new Label("Autor"), autor, EstiloVisual.texto("Pessoa responsável pela autoria.")), 1, 1);
        grid.add(campo(new Label("Ano de publicação"), ano,
            EstiloVisual.texto("Ano da edição que está cadastrando.")), 0, 2);
        grid.add(campo(labelTexto, textoExtra, ajudaTexto), 1, 2);
        grid.add(campo(labelNumero, numeroExtra, ajudaNumero), 0, 3, 2, 1);
        atualizarCampos();

        erro.setWrapText(true);
        erro.setMaxWidth(Double.MAX_VALUE);
        erro.setStyle("-fx-background-color: " + EstiloVisual.perigo() + ";"
            + "-fx-text-fill: " + EstiloVisual.texto() + ";"
            + "-fx-background-radius: 9; -fx-border-radius: 9; -fx-border-color: " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.23) + "; -fx-padding: 9;");
        limparErro();
        
        Button buscarObra = EstiloVisual.botaoPrincipal("Pesquisar obra online");
        
        buscarObra.setOnAction(e -> buscarNoCatalogo());

        painelCatalogo.setPadding(new Insets(14));
        painelCatalogo.setStyle(EstiloVisual.superficie());
               
        
        Button buscarCapa = EstiloVisual.botao("Pesquisar capa online");
        Button importarCapa = EstiloVisual.botao("Importar capa local");
        Button removerCapa = EstiloVisual.botao("Remover seleção");


        buscarCapa.setOnAction(e -> escolherCapaOnline());
        importarCapa.setOnAction(e -> escolherCapaLocal());
        removerCapa.setOnAction(e -> limparCapaPendente());

        previaCapa.setFitWidth(90);
        previaCapa.setFitHeight(135);
        previaCapa.setPreserveRatio(true);
        previaCapa.setSmooth(true);

        StackPane suporteCapa = new StackPane(previaCapa);
        suporteCapa.setMinSize(90, 135);
        suporteCapa.setMaxSize(90, 135);
        suporteCapa.setStyle(EstiloVisual.superficie());

        avisoCapa.setWrapText(true);

        VBox acoesCapa = new VBox(8, buscarCapa, importarCapa, removerCapa);
        HBox areaCapa = new HBox(14, suporteCapa, acoesCapa);

        painelCatalogo.getChildren().addAll(
        EstiloVisual.texto("CADASTRO ASSISTIDO"), avisoCatalogo, buscarObra,
        EstiloVisual.texto("CAPA DO MATERIAL"), areaCapa, avisoCapa);
   

        VBox conteudo = new VBox(14, EstiloVisual.marca(), EstiloVisual.texto("THEORIA / ACERVO"),
          EstiloVisual.titulo("Novo material"),
          EstiloVisual.texto("Preencha as informações da obra. Todos os campos são obrigatórios."),
          painelCatalogo, grid, erro);

        conteudo.setPadding(new Insets(18));
        conteudo.setStyle("-fx-background-color: transparent;");
        ScrollPane rolagem = new ScrollPane(EstiloVisual.ambiente(conteudo));
        rolagem.setFitToWidth(true);
        rolagem.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rolagem.setPrefViewportHeight(470);
        rolagem.setStyle("-fx-background-color: transparent; -fx-background: "
            + EstiloVisual.fundo() + "; -fx-padding: 0;");
        painel.setContent(rolagem);
        painel.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button salvar = (Button) painel.lookupButton(ButtonType.OK);
        salvar.setText("Validar material");
        EstiloVisual.aplicarBotao(salvar, true);
        EstiloVisual.microinteracao(salvar);
        Button cancelar = (Button) painel.lookupButton(ButtonType.CANCEL);
        cancelar.setText("Cancelar");
        EstiloVisual.aplicarBotao(cancelar, false);
        EstiloVisual.microinteracao(cancelar);
        salvar.addEventFilter(ActionEvent.ACTION, e -> {
            try {
                validar();
                aoSalvar.run();
                limparErro();
            } catch (RuntimeException ex) {
                e.consume();
                erro.setText(ex.getMessage());
                erro.setManaged(true);
                erro.setVisible(true);
                rolagem.setVvalue(1);
            }
        });
    }

    private VBox campo(Label rotulo, Control controle, Label ajuda) {
        rotulo.setStyle("-fx-font-weight: bold; -fx-text-fill: " + EstiloVisual.texto() + ";");
        rotulo.setLabelFor(controle);
        ajuda.setStyle("-fx-font-size: 11px; -fx-text-fill: " + EstiloVisual.secundario() + ";");
        ajuda.setWrapText(true);
        controle.setMaxWidth(Double.MAX_VALUE);
        return new VBox(5, rotulo, controle, ajuda);
    }

    private void prepararCampo(TextField campo, String exemplo) {
        campo.setPromptText(exemplo);
        campo.setStyle(EstiloVisual.fundo(EstiloVisual.painel()) + "-fx-text-fill: " + EstiloVisual.texto() + ";"
            + "-fx-prompt-text-fill: " + EstiloVisual.secundario() + ";"
            + "-fx-background-radius: 9; -fx-border-radius: 9; -fx-border-color: " + EstiloVisual.transparente(EstiloVisual.destaque(), 0.23) + "; -fx-padding: 9;");
        campo.textProperty().addListener((obs, antes, depois) -> limparErro());
    }

    private void limparErro() {
        erro.setText("");
        erro.setVisible(false);
        erro.setManaged(false);
    }

    private void atualizarCampos() {
        boolean livro = "Livro".equals(getTipo());
        labelTexto.setText(livro ? "ISBN" : "Editora");
        labelNumero.setText(livro ? "Páginas" : "Volume");
        ajudaTexto.setText(livro ? "Identificador da edição do livro, geralmente na contracapa."
            : "Empresa que publicou a obra.");
        ajudaNumero.setText(livro ? "Quantidade total de páginas da edição." : "Número do volume ou edição da série.");
        textoExtra.setPromptText(livro ? "Ex.: 978-85-00000-00-0" : "Ex.: Panini");
        numeroExtra.setPromptText(livro ? "Ex.: 250" : "Ex.: 1");
    }

    public void preencher(int codigo, String categoria, String nome, String escritor,
        int publicacao, String extra, int quantidade) {
        painelCatalogo.setVisible(false);
        painelCatalogo.setManaged(false);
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
        setTitle("Theoria — Editar material");
        ((Button) getDialogPane().lookupButton(ButtonType.OK)).setText("Salvar alterações");
    }

    private int numeroPositivo(TextField campo, String nome) {
        String valor = campo.getText().trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Preencha o campo " + nome + ".");
        }
        if (valor.matches(".*\\p{L}.*")) {
            throw new IllegalArgumentException(nome + ": use números, não letras.");
        }
        if (!valor.matches("[+-]?\\d+")) {
            throw new IllegalArgumentException(nome + ": informe um número inteiro, sem vírgulas, pontos ou outros símbolos.");
        }
        int n;
        try {
            n = Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nome + ": número fora do limite permitido.");
        }
        if (n <= 0) {
            throw new IllegalArgumentException(nome + ": o número deve ser maior que zero.");
        }
        return n;
    }

    private void obrigatorio(String valor, String nome) {
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Preencha o campo " + nome + ".");
        }
    }

    public String getTipo() {
        return tipo.getValue();
    }

    public int getId() {
        return numeroPositivo(id, "ID");
    }

    public String getTitulo() {
        return titulo.getText().trim();
    }

    public String getAutor() {
        return autor.getText().trim();
    }

    public int getAno() {
        return numeroPositivo(ano, "Ano de publicação");
    }

    public String getTextoExtra() {
        return textoExtra.getText().trim();
    }

    public int getNumeroExtra() {
        return numeroPositivo(numeroExtra, labelNumero.getText());
    }

    public void validar() {
        getId();
        obrigatorio(getTitulo(), "Título");
        obrigatorio(getAutor(), "Autor");
        if (getAno() > Year.now().getValue()) {
            throw new IllegalArgumentException("O ano de publicação não pode estar no futuro.");
        }
        obrigatorio(getTextoExtra(), labelTexto.getText());
        getNumeroExtra();
    }

    private void buscarNoCatalogo() {
        BuscaObrasDialog dialogo = new BuscaObrasDialog(titulo.getText().trim());

        dialogo.initOwner(getDialogPane().getScene().getWindow());

        dialogo.showAndWait().ifPresent(obra -> {
            limparCapaPendente();

            avisoCapa.setText("Nenhuma capa selecionada para o cadastro.");
        
            titulo.setText(obra.getTitulo());
            autor.setText(obra.getAutor());

            ano.clear();
            textoExtra.clear();
            numeroExtra.clear();
        
            if (obra.getAnoOriginal() > 0 && obra.getAnoOriginal() <= Year.now().getValue()) {
                ano.setText(String.valueOf(obra.getAnoOriginal()));
                avisoCatalogo.setText("Ano original sugerido. Confira o ano da edição.");
            } else {
                avisoCatalogo.setText("Obra encontrada. Complete os dados da edição.");
            }

            avisoCatalogo.setStyle("-fx-text-fill: " + EstiloVisual.sucesso() + ";");
        
            BuscaEdicoesDialog edicoes = new BuscaEdicoesDialog(obra, dialogo.isSomentePortugues());
            edicoes.initOwner(getDialogPane().getScene().getWindow());
        
            edicoes.showAndWait().ifPresent(edicao -> {
            
                aplicarEdicao(obra, edicao, edicoes.getCapaSelecionada());
        
            });
            
            limparErro();
        });
    }
    
    public void sugerirId(int codigo) {
        if (codigo > 0) {
            id.setText(String.valueOf(codigo));
        }
    }
    
    private void aplicarEdicao(ResultadoObra obra, ResultadoEdicao edicao, Image imagem) {
        limparCapaPendente();

        titulo.setText(edicao.getTitulo());
        autor.setText(obra.getAutor());

        ano.clear();
        textoExtra.clear();
        numeroExtra.clear();

        if (edicao.getAno() > 0 && edicao.getAno() <= Year.now().getValue()) {
            ano.setText(String.valueOf(edicao.getAno()));
        }
    
        if ("Livro".equals(getTipo())) {
            textoExtra.setText(edicao.getIsbn());

            if (edicao.getPaginas() > 0) {
                numeroExtra.setText(String.valueOf(edicao.getPaginas()));
            }
        } else {
            textoExtra.setText(edicao.getEditora());

            if (edicao.getVolume() > 0) { 
                numeroExtra.setText(String.valueOf(edicao.getVolume()));
            }
        }

        if (imagem != null && edicao.possuiCapa()) {
            capaPendente = imagem;
            atualizarPreviaCapa();

            resultadoCapaPendente = new ResultadoCapa(edicao.getTitulo(), obra.getAutor(),
            edicao.getIsbn(), edicao.getUrlCapa(), String.valueOf(edicao.getIdCapa()), "OPEN_LIBRARY");
        
            avisoCapa.setText("Capa selecionada. Será adicionada ao salvar.");
            avisoCapa.setStyle("-fx-text-fill: " + EstiloVisual.sucesso() + ";");
        } else {
            avisoCapa.setText("Nenhuma capa selecionada para o cadastro.");
        }

        avisoCatalogo.setText("Dados da edição importados. Confira e complete os campos antes de salvar.");

        limparErro();

    }   

    private void limparCapaPendente() {
        capaPendente = null;
        resultadoCapaPendente = null;

        atualizarPreviaCapa();

        avisoCapa.setText("Nenhuma capa selecionada para o cadastro.");
        avisoCapa.setStyle("-fx-text-fill: " + EstiloVisual.secundario() + ";");
    }
    
    public boolean aplicarCapaSelecionada() throws IOException {
    
        return aplicarCapaSelecionada(getId());

    }

    public boolean aplicarCapaSelecionada(int idMaterial) throws IOException {
        if (capaPendente == null) {
            return false;
        }
    
        if (resultadoCapaPendente == null) {
            CapasSessao.definir(idMaterial, capaPendente);
        } else {
            CapasSessao.definirOnline(idMaterial, capaPendente, resultadoCapaPendente);    
        }

        return true;
    }
   
    private void escolherCapaOnline() {
        BuscaCapasDialog dialogo = new BuscaCapasDialog(
        new OpenLibraryService(), titulo.getText().trim());
    
        dialogo.initOwner(getDialogPane().getScene().getWindow());
    
        dialogo.showAndWait().ifPresent(resultado -> {
            Image imagem = dialogo.getImagemSelecionada();
        
            if (imagem != null && !imagem.isError()) {    
                capaPendente = imagem;    
                resultadoCapaPendente = resultado;
    
                atualizarPreviaCapa();

                avisoCapa.setText("Capa online selecionada. Confira se corresponde à edição.");
                avisoCapa.setStyle("-fx-text-fill: " + EstiloVisual.sucesso() + ";");
            }
        });
    }

    private void escolherCapaLocal() {
        FileChooser seletor = new FileChooser();

        seletor.setTitle("Selecionar capa");

        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter(
        "Imagens PNG e JPEG", "*.png", "*.jpg", "*.jpeg", "*.PNG", "*.JPG", "*.JPEG"));

        File arquivo = seletor.showOpenDialog(getDialogPane().getScene().getWindow());

        if (arquivo == null) {
            return;
        }
    
        try {
            capaPendente = CapasSessao.carregarLocal(arquivo);
            resultadoCapaPendente = null;
        
            atualizarPreviaCapa();

            avisoCapa.setText("Capa local selecionada. Será adicionada ao salvar.");
            avisoCapa.setStyle("-fx-text-fill: " + EstiloVisual.sucesso() + ";");

        } catch (IOException | RuntimeException ex) {
            avisoCapa.setText("Não foi possível importar: " + ex.getMessage());
            avisoCapa.setStyle("-fx-text-fill: " + EstiloVisual.erroTexto() + ";");
        }
    }

    private void atualizarPreviaCapa() {
        previaCapa.setImage(capaPendente);
    }    

    public Image getCapaPendente() {  
        return capaPendente;
    }

    public ResultadoCapa getResultadoCapaPendente() {   
        return resultadoCapaPendente;
    }
}
