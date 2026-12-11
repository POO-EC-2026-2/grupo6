package service.capas;

import java.io.IOException;
import java.util.List;

public interface ProvedorCapas {

    String getNome();

    List<ResultadoCapa> pesquisar(String termo) throws IOException, InterruptedException;
}
