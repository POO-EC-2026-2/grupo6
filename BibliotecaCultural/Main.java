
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
import service.capas.CapaService;
import service.capas.ArmazenadorCapas;

import view.BibliotecaView;

public class Main extends Application {

    private ConexaoBanco conexaoBanco;

    @Override
    public void start(Stage stage) throws Exception {

        try {
            conexaoBanco = new ConexaoBanco();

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

            AcervoService acervoService = new AcervoService(
                acervoRepository,
                reservaRepository,
                conexaoBanco.getGerenciadorTransacao()
            );

            CapaService capaService = new CapaService(
                acervoService,
                new ArmazenadorCapas()
            );

            LeitorService leitorService = new LeitorService(
                leitorRepository,
                reservaRepository,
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

            CatalogoController catalogoController =
                new CatalogoController(acervoService);

            LeitorController leitorController =
                new LeitorController(leitorService);

            CirculacaoController circulacaoController =
                new CirculacaoController(
                    emprestimoService,
                    reservaService
                );

            BibliotecaController bibliotecaController =
                new BibliotecaController(
                    catalogoController,
                    leitorController,
                    circulacaoController
                );

            BibliotecaView view =
                new BibliotecaView(
                    bibliotecaController,
                    capaService
                );

            view.iniciarTela(stage);

        } catch (Exception erro) {

            try {
                fecharConexao();
            } catch (Exception erroFechamento) {
                erro.addSuppressed(erroFechamento);
            }

            throw erro;
        }
    }

    private void fecharConexao() throws Exception {
        if (conexaoBanco != null) {
            conexaoBanco.close();
            conexaoBanco = null;
        }
    }

    @Override
    public void stop() throws Exception {
        fecharConexao();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
