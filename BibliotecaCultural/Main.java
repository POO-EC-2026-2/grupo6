
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Label titulo = new Label("T H E O R I A");

        titulo.setStyle(
            "-fx-font-size: 42px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #E8E9DC;"
        );

        Label subtitulo = new Label("A C E R V O");

        subtitulo.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-text-fill: #B9CAA7;"
        );

        VBox layout = new VBox(12);

        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(titulo, subtitulo);

        layout.setStyle(
            "-fx-background-color: #141C18;"
        );

        Scene cena = new Scene(layout, 1000, 650);

        stage.setTitle("Theoria - Acervo");
        stage.setScene(cena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
