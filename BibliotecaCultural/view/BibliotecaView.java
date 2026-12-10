package view;

import java.util.ArrayList;
import controller.BibliotecaController;
import model.*;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class BibliotecaView {
    private final BibliotecaController controller;
    private BorderPane layout;

    public BibliotecaView(BibliotecaController controller) {
        this.controller = controller;
    }
    private Button[] botoes;

    public void iniciarTela(Stage stage) {
        CapasSessao.limpar();
        layout = new BorderPane();
        layout.setStyle("-fx-background-color: transparent;");
        layout.setLeft(criarMenu());
        mostrarInicio();
        stage.setTitle("Theoria - Acervo");
        stage.setScene(new Scene(EstiloVisual.ambiente(layout), 1100, 700));
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    private VBox criarMenu() {
        VBox menu = new VBox(12);
        menu.setPadding(new Insets(24));
        menu.setPrefWidth(220);
        menu.setStyle("-fx-background-color: rgba(12,19,15,0.90); -fx-border-color: transparent rgba(185,202,167,0.18) transparent transparent;");
        menu.getChildren().addAll(EstiloVisual.marca(),
            EstiloVisual.texto("ΘΕΩΡΙΑ  /  ACERVO"),
            EstiloVisual.texto("BIBLIOTECA"));
        String[] nomes = {
            "Visão geral",
            "Meu acervo",
            "Cadastrar",
            "Sobre",
            "Estante"
        };
        botoes = new Button[nomes.length];
        for (int i = 0; i < nomes.length; i++) {
            botoes[i] = EstiloVisual.botao(nomes[i]);
            botoes[i].setMaxWidth(Double.MAX_VALUE);
            menu.getChildren().add(botoes[i]);
        }
        botoes[0].setOnAction(e -> mostrarInicio());
        botoes[1].setOnAction(e -> mostrarAcervo());
        botoes[2].setOnAction(e -> mostrarCadastro());
        botoes[3].setOnAction(e -> mostrarSobre());
        botoes[4].setOnAction(e -> mostrarEstante());
        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);
        menu.getChildren().addAll(espaco, EstiloVisual.texto("Grupo 6 · UFG\nEtapa 1 · v0.1"));
        return menu;
    }

    private VBox criarPagina(int indice, String titulo, String descricao) {
        for (int i = 0; i < botoes.length; i++) {
            EstiloVisual.aplicarBotao(botoes[i], i == indice);
        }
        VBox pagina = new VBox(18);
        pagina.setPadding(new Insets(30));
        pagina.getChildren().addAll(EstiloVisual.texto("THEORIA / " + botoes[indice].getText().toUpperCase()),
            EstiloVisual.titulo(titulo), EstiloVisual.texto(descricao));
        return pagina;
    }

    private VBox criarCartao(String nome, String valor) {
        VBox cartao = new VBox(10, EstiloVisual.texto(nome), EstiloVisual.titulo(valor));
        cartao.setPadding(new Insets(18));
        cartao.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(cartao, Priority.ALWAYS);
        cartao.setStyle(EstiloVisual.superficie());
        return cartao;
    }
    
    private void mostrarInicio() {
        VBox pagina = criarPagina(
        0,
        "Seu universo literário.",
        "Organize livros, mangás e histórias em quadrinhos."
        );
    
        PainelVisaoGeral painel = new PainelVisaoGeral(
        controller.consultarAcervo(),
        this::mostrarCadastro
        );
        
        pagina.getChildren().add(painel);

        javafx.scene.control.ScrollPane rolagem =
        new javafx.scene.control.ScrollPane(pagina);
        rolagem.setFitToWidth(true);
        rolagem.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-background: transparent;"
        );
        layout.setCenter(rolagem);
        EstiloVisual.revelar(pagina);
    }


    private String categoria(ItemAcervo item) {
        if (item instanceof Livro) return "Livro";
        return ((MangaHQs) item).getTipo();
    }

    private ItemAcervo buscar(int id) {
        for (ItemAcervo item : controller.consultarAcervo())
            if (item.getId() == id) return item;
        return null;
    }

    private void atualizarTabela(TabelaAcervo tabela) {
        ArrayList<TabelaAcervo.Linha> linhas = new ArrayList<>();
        for (ItemAcervo item : controller.consultarAcervo()) {
            linhas.add(new TabelaAcervo.Linha(item.getId(), item.getTitulo(),
                item.getAutor(), categoria(item), item.getAnoPublicacao(),
                item.isDisponivel() ? "Disponível" : "Indisponível"));
        }
        tabela.atualizar(linhas);
    }

    private void mostrarAcervo() {
        VBox pagina = criarPagina(1, "Minha coleção",
            "Consulte, pesquise e organize seus materiais.");
        TabelaAcervo tabela = new TabelaAcervo();
        VBox.setVgrow(tabela, Priority.ALWAYS);
        atualizarTabela(tabela);
        Button novo = EstiloVisual.botaoPrincipal("+ Novo material");
        Button editar = EstiloVisual.botao("Editar");
        Button remover = EstiloVisual.botao("Remover");
        Button prazo = EstiloVisual.botao("Prazo de devolução");
        editar.disableProperty().bind(tabela.semSelecao());
        remover.disableProperty().bind(tabela.semSelecao());
        prazo.disableProperty().bind(tabela.semSelecao());
        Label retorno = EstiloVisual.texto("Selecione um material para editar, remover ou consultar seu prazo.");
        novo.setOnAction(e -> {
            if (abrirFormulario(null, retorno)) atualizarTabela(tabela);
        });
        editar.setOnAction(e -> {
            ItemAcervo item = buscar(tabela.getSelecionado().getId());
            if (item != null && abrirFormulario(item, retorno)) atualizarTabela(tabela);
        });
        remover.setOnAction(e -> {
            int id = tabela.getSelecionado().getId();
            Alert alerta = alerta(Alert.AlertType.CONFIRMATION, "Remover material",
                "Confirma a remoção do material de ID " + id + "?");
            if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try {
                    boolean removido = controller.removerMaterial(id);
                    if (removido) {
                        CapasSessao.remover(id);
                    }
                    retorno.setText(removido ? "Material removido." : "Material não encontrado.");
                    atualizarTabela(tabela);
                } catch (RuntimeException ex) { retorno.setText("Erro: " + ex.getMessage()); }
            }
        });
        prazo.setOnAction(e -> {
            try {
                int dias = controller.calcularPrazo(tabela.getSelecionado().getId());
                if (dias <= 0) throw new IllegalArgumentException("Prazo não definido.");
                alerta(Alert.AlertType.INFORMATION, "Prazo de devolução",
                    "Prazo previsto para a categoria: " + dias + " dias.").showAndWait();
            } catch (RuntimeException ex) { retorno.setText("Erro: " + ex.getMessage()); }
        });
        HBox acoes = new HBox(12, editar, remover, prazo);
        pagina.getChildren().addAll(novo, tabela, acoes, retorno);
        layout.setCenter(pagina);
        EstiloVisual.revelar(pagina);
    }

    private Alert alerta(Alert.AlertType tipo, String titulo, String texto) {
        Alert a = new Alert(tipo, texto);
        a.setTitle("Theoria — " + titulo);
        a.setHeaderText(null);
        a.initOwner(layout.getScene().getWindow());
        a.getDialogPane().setStyle(EstiloVisual.fundoGradiente()
            + "-fx-base: " + EstiloVisual.PAINEL + "; -fx-text-background-color: " + EstiloVisual.TEXTO + ";");
        return a;
    }

    private boolean abrirFormulario(ItemAcervo existente, Label retorno) {
        FormularioMaterial form = new FormularioMaterial();
        form.initOwner(layout.getScene().getWindow());
        if (existente == null) {
            ((Button)form.getDialogPane().lookupButton(ButtonType.OK)).setText("Salvar material");
        } else if (existente instanceof Livro) {
            Livro livro = (Livro) existente;
            form.preencher(livro.getId(), "Livro", livro.getTitulo(), livro.getAutor(),
                livro.getAnoPublicacao(), livro.getIsbn(), livro.getNumeroPaginas());
        } else {
            MangaHQs manga = (MangaHQs) existente;
            form.preencher(manga.getId(), categoria(manga), manga.getTitulo(), manga.getAutor(),
                manga.getAnoPublicacao(), manga.getEditora(), manga.getVolume());
        }
        // erros de negócio mantêm o diálogo aberto para correção
        final boolean[] salvo = {false};
        form.definirAoSalvar(() -> {
            if (existente == null) {
                if (buscar(form.getId()) != null)
                    throw new IllegalArgumentException("Já existe um material com esse ID.");
                if ("Livro".equals(form.getTipo())) {
                    controller.cadastrarLivro(form.getId(), form.getTitulo(), form.getAutor(),
                        form.getAno(), form.getTextoExtra(), form.getNumeroExtra());
                } else {
                    controller.cadastrarMangaHQ(form.getId(), form.getTitulo(), form.getAutor(),
                        form.getAno(), form.getNumeroExtra(), form.getTextoExtra(), form.getTipo());
                }
                if (buscar(form.getId()) == null)
                    throw new IllegalArgumentException("O Controller não confirmou o cadastro.");
            } else {
                ItemAcervo atualizado;
                if (existente instanceof Livro) {
                    atualizado = new Livro(existente.getId(), form.getTitulo(), form.getAutor(),
                        form.getAno(), form.getTextoExtra(), form.getNumeroExtra());
                } else {
                    atualizado = new MangaHQs(existente.getId(), form.getTitulo(), form.getAutor(),
                        form.getAno(), form.getNumeroExtra(), form.getTextoExtra(), categoria(existente));
                }
                atualizado.setDisponivel(existente.isDisponivel());
                if (!controller.atualizarMaterial(atualizado))
                    throw new IllegalArgumentException("Não foi possível atualizar o material.");
            }
            salvo[0] = true;
        });
        form.showAndWait();
        if (salvo[0]) retorno.setText(existente == null ? "Material cadastrado com sucesso!" : "Material atualizado com sucesso!");
        return salvo[0];
    }

    private void mostrarCadastro() {
        VBox pagina = criarPagina(2, "Cadastrar material", "Adicione um material à biblioteca.");
        Button abrir = EstiloVisual.botaoPrincipal("Abrir formulário");
        Label retorno = EstiloVisual.texto("");
        abrir.setOnAction(e -> abrirFormulario(null, retorno));
        VBox guia = new VBox(10,
            EstiloVisual.texto("GUIA DE CADASTRO"),
            EstiloVisual.texto("ID — código único para localizar cada registro da biblioteca."),
            EstiloVisual.texto("Livros — informe o ISBN da edição e o total de páginas."),
            EstiloVisual.texto("Mangás e HQs — informe a editora e o número do volume."),
            EstiloVisual.texto("Título, autor e ano são informações comuns a todas as categorias."));
        guia.setPadding(new Insets(18));
        guia.setStyle(EstiloVisual.superficie());
        pagina.getChildren().addAll(abrir, guia, retorno);
        layout.setCenter(pagina);
        EstiloVisual.revelar(pagina);
    }

    private void mostrarSobre() {
        VBox pagina = criarPagina(3, "Sobre o Theoria", "Biblioteca Cultural — Grupo 6");
        pagina.getChildren().addAll(EstiloVisual.texto("Universidade Federal de Goiás — POO"),
            EstiloVisual.texto("Marcos — Líder e Frontend"),
            EstiloVisual.texto("Uriel — Backend, Controller e QA"),
            EstiloVisual.texto("Rychard — Arquitetura e Documentação"));
        layout.setCenter(pagina);
        EstiloVisual.revelar(pagina);
    }
   
    private void mostrarEstante() {
        VBox pagina = criarPagina(
        4,
        "Minha estante",
        "Explore e organize seu universo literário."
        );
    
        EstanteVisual estante = new EstanteVisual(
        controller.consultarAcervo(),
        this::mostrarDetalhesMaterial
        );

        VBox.setVgrow(
        estante,
        Priority.ALWAYS
        );
    
        pagina.getChildren().add(estante);

    
        layout.setCenter(pagina);
        EstiloVisual.revelar(pagina);
    }

    private void mostrarDetalhesMaterial(
        ItemAcervo material) {
            DetalhesMaterial detalhes =
        new DetalhesMaterial(material);

        detalhes.initOwner(
        layout.getScene().getWindow()
        );

        detalhes.showAndWait();
    
        if (detalhes.isCapaAlterada()) {
            mostrarEstante();
        }
    }
}
