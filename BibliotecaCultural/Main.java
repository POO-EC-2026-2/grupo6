import javafx.application.Application;
import javafx.stage.Stage;
import controller.BibliotecaController;
import view.BibliotecaView;

public class Main extends Application {
    @Override public void start(Stage stage) {
        BibliotecaController controller = new BibliotecaController();
        new BibliotecaView(controller).iniciarTela(stage);
    }
    public static void main(String[] args) { launch(args); }
}
