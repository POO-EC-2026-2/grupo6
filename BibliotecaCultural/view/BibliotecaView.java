package view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class BibliotecaView {
    private BorderPane layout;
    private Button[] botoes;

    public void iniciarTela(Stage stage) {
        layout = new BorderPane();
        layout.setStyle(EstiloVisual.fundo(EstiloVisual.FUNDO));
        layout.setLeft(criarMenu());
        mostrarInicio();
        stage.setTitle("Theoria - Acervo");
        stage.setScene(new Scene(layout, 1100, 700));
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    private VBox criarMenu() {
        VBox menu = new VBox(12);
        menu.setPadding(new Insets(24));
        menu.setPrefWidth(220);
        menu.setStyle(EstiloVisual.fundo(EstiloVisual.MENU));
        menu.getChildren().addAll(EstiloVisual.titulo("THEORIA"),
            EstiloVisual.texto("ΘΕΩΡΙΑ  /  ACERVO"),
            EstiloVisual.texto("BIBLIOTECA"));
        String[] nomes = {"Visão geral", "Meu acervo", "Cadastrar", "Sobre"};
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
        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);
        menu.getChildren().addAll(espaco, EstiloVisual.texto("Grupo 6 · UFG\nEtapa 1 · v0.1"));
        return menu;
    }

    private VBox criarPagina(int indice, String titulo, String descricao) {
        for (int i = 0; i < botoes.length; i++) {
            botoes[i].setStyle((i == indice ? EstiloVisual.botaoPrincipal("") : EstiloVisual.botao("")).getStyle());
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
        cartao.setStyle(EstiloVisual.fundo(EstiloVisual.PAINEL) + "-fx-background-radius: 10;");
        return cartao;
    }

    private void mostrarInicio() {
        VBox pagina = criarPagina(0, "Seu universo literário.", "Organize livros, mangás e histórias em quadrinhos.");
        HBox indicadores = new HBox(12, criarCartao("Materiais", "--"),
            criarCartao("Livros", "--"), criarCartao("Mangás e HQs", "--"));
        Button novo = EstiloVisual.botaoPrincipal("+ Novo material");
        novo.setOnAction(e -> mostrarCadastro());
        pagina.getChildren().addAll(indicadores, novo,
            criarCartao("Bem-vindo ao Theoria", "Biblioteca Cultural"),
            EstiloVisual.texto("Indicadores aguardando integração com o Controller."));
        layout.setCenter(pagina);
    }

    private void mostrarAcervo() {
        VBox pagina = criarPagina(1, "Minha coleção",
            "Consulte, pesquise e organize seus materiais.");

        TabelaAcervo tabela = new TabelaAcervo();
        VBox.setVgrow(tabela, Priority.ALWAYS);

        Button novo = EstiloVisual.botaoPrincipal("+ Novo material");
        novo.setOnAction(e -> mostrarCadastro());
        Button editar = EstiloVisual.botao("Editar");
        Button remover = EstiloVisual.botao("Remover");
        Button prazo = EstiloVisual.botao("Prazo de devolução");

        // As ações dependem do Controller, ainda não integrado.
        editar.setDisable(true);
        remover.setDisable(true);
        prazo.setDisable(true);

        HBox acoes = new HBox(12, editar, remover, prazo);
        pagina.getChildren().addAll(novo, tabela, acoes,
            EstiloVisual.texto("Operações do acervo aguardando integração com o Controller."));
        layout.setCenter(pagina);
    }

    private void mostrarCadastro() {
        VBox pagina = criarPagina(2, "Cadastrar material", "Adicione um material à biblioteca.");
        Button abrir = EstiloVisual.botaoPrincipal("Abrir formulário");
        Label retorno = EstiloVisual.texto("");
        retorno.setVisible(false);
        retorno.setManaged(false);
        abrir.setOnAction(e -> {
            FormularioMaterial form = new FormularioMaterial();
            if (form.showAndWait().orElse(javafx.scene.control.ButtonType.CANCEL)
                    == javafx.scene.control.ButtonType.OK) {
                retorno.setText("Dados validados com sucesso. Nenhum material foi salvo: falta integrar o Controller.");
                retorno.setStyle("-fx-text-fill: " + EstiloVisual.DESTAQUE + "; -fx-font-size: 14px;");
                retorno.setManaged(true);
                retorno.setVisible(true);
            }
        });
        VBox guia = new VBox(10,
            EstiloVisual.texto("GUIA DE CADASTRO"),
            EstiloVisual.texto("ID — código único para localizar cada registro da biblioteca."),
            EstiloVisual.texto("Livros — informe o ISBN da edição e o total de páginas."),
            EstiloVisual.texto("Mangás e HQs — informe a editora e o número do volume."),
            EstiloVisual.texto("Título, autor e ano são informações comuns a todas as categorias."));
        guia.setPadding(new Insets(18));
        guia.setStyle(EstiloVisual.fundo(EstiloVisual.PAINEL) + "-fx-background-radius: 10;");
        pagina.getChildren().addAll(abrir, guia, retorno,
            EstiloVisual.texto("Prévia do formulário, sem armazenamento."));
        layout.setCenter(pagina);
    }

    private void mostrarSobre() {
        VBox pagina = criarPagina(3, "Sobre o Theoria", "Biblioteca Cultural — Grupo 6");
        pagina.getChildren().addAll(EstiloVisual.texto("Universidade Federal de Goiás — POO"),
            EstiloVisual.texto("Marcos — Líder e Frontend"),
            EstiloVisual.texto("Uriel — Backend, Controller e QA"),
            EstiloVisual.texto("Rychard — Arquitetura e Documentação"));
        layout.setCenter(pagina);
    }
}
