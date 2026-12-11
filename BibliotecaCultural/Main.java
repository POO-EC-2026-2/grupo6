
import javafx.application.Application;
import javafx.stage.Stage;

import controller.BibliotecaController;
import controller.CatalogoController;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;

import service.acervo.AcervoService;

import view.BibliotecaView;

/**
 * Ponto de entrada da aplicação Theoria.
 *
 * Inicializa a persistência SQLite, os serviços
 * e os controllers antes de abrir a interface.
 */
public class Main extends Application {

    private ConexaoBanco conexaoBanco;

    @Override
    public void start(Stage stage) throws Exception {

        try {
            // Inicializa o banco de dados.
            conexaoBanco = new ConexaoBanco();

            // Inicializa o repositório do catálogo.
            AcervoRepositoryORMLite acervoRepository =
                new AcervoRepositoryORMLite(
                    conexaoBanco.getConnectionSource()
                );

            // Inicializa o serviço do acervo.
            AcervoService acervoService = new AcervoService(
                acervoRepository,
                conexaoBanco.getGerenciadorTransacao()
            );

            // Inicializa o controller específico do catálogo.
            CatalogoController catalogoController =
                new CatalogoController(acervoService);

            // Inicializa a fachada principal.
            BibliotecaController bibliotecaController =
                new BibliotecaController(catalogoController);

            // Abre a interface.
            BibliotecaView view =
                new BibliotecaView(bibliotecaController);

            view.iniciarTela(stage);

        } catch (Exception erro) {

            if (conexaoBanco != null) {
                try {
                    conexaoBanco.close();
                } catch (Exception erroFechamento) {
                    erro.addSuppressed(erroFechamento);
                }
            }

            throw erro;
        }
    }

    /**
     * Fecha a conexão com o banco ao encerrar a aplicação.
     */
    @Override
    public void stop() throws Exception {

        if (conexaoBanco != null) {
            conexaoBanco.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
