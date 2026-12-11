
import javafx.application.Application;
import javafx.stage.Stage;

import controller.BibliotecaController;
import controller.CatalogoController;
import controller.LeitorController;
import controller.CirculacaoController;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.leitor.LeitorService;
import service.emprestimo.EmprestimoService;
import service.reserva.ReservaService;

import view.BibliotecaView;

public class Main extends Application {

    private ConexaoBanco conexaoBanco;

    @Override
    public void start(Stage stage) throws Exception {

        try {
            conexaoBanco = new ConexaoBanco();

            // REPOSITÓRIOS

            AcervoRepositoryORMLite acervoRepository =
                new AcervoRepositoryORMLite(
                    conexaoBanco.getConnectionSource()
                );

            LeitorRepositoryORMLite leitorRepository =
                new LeitorRepositoryORMLite(
                    conexaoBanco.getConnectionSource()
                );

            EmprestimoRepositoryORMLite emprestimoRepository =
                new EmprestimoRepositoryORMLite(
                    conexaoBanco.getConnectionSource()
                );

            ReservaRepositoryORMLite reservaRepository =
                new ReservaRepositoryORMLite(
                    conexaoBanco.getConnectionSource()
                );

            // SERVIÇOS

            AcervoService acervoService = new AcervoService(
                acervoRepository,
                conexaoBanco.getGerenciadorTransacao()
            );

            LeitorService leitorService = new LeitorService(
                leitorRepository,
                conexaoBanco.getGerenciadorTransacao()
            );

            EmprestimoService emprestimoService =
                new EmprestimoService(
                    emprestimoRepository,
                    leitorRepository,
                    acervoRepository,
                    reservaRepository,
                    conexaoBanco.getGerenciadorTransacao()
                );

            ReservaService reservaService = new ReservaService(
                reservaRepository,
                leitorRepository,
                acervoRepository,
                emprestimoRepository,
                conexaoBanco.getGerenciadorTransacao()
            );

            // CONTROLLERS

            CatalogoController catalogoController =
                new CatalogoController(acervoService);

            LeitorController leitorController =
                new LeitorController(leitorService);

            CirculacaoController circulacaoController =
                new CirculacaoController(
                    emprestimoService,
                    reservaService
                );

            // FACHADA PRINCIPAL

            BibliotecaController bibliotecaController =
                new BibliotecaController(
                    catalogoController,
                    leitorController,
                    circulacaoController
                );

            // INTERFACE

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
