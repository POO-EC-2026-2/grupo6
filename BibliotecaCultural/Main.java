
import javafx.application.Application;
import javafx.stage.Stage;
import view.BibliotecaView;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        new BibliotecaView().iniciarTela(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
