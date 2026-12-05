
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;

import view.EstiloVisual;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Label titulo = EstiloVisual.titulo("T H E O R I A");
        Label subtitulo = EstiloVisual.texto("A C E R V O");

        VBox layout = new VBox(12);

        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(titulo, subtitulo);

        layout.setStyle(
            EstiloVisual.fundo(EstiloVisual.FUNDO)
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
