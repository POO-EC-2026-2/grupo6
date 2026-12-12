
package service.capas;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import javax.imageio.ImageIO;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;

public class ArmazenadorCapas {

    private static final Path DIRETORIO =
        Paths.get("dados", "capas")
            .toAbsolutePath()
            .normalize();

    public ArmazenadorCapas() {
    }

    /**
     * Salva a capa em PNG e retorna seu caminho relativo.
     */
    public String salvar(int materialId, Image imagem)
            throws IOException {

        if (materialId <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }

        if (imagem == null
                || imagem.isError()
                || imagem.getWidth() <= 0
                || imagem.getHeight() <= 0) {
            throw new IOException(
                "A imagem da capa é inválida."
            );
        }

        PixelReader leitor = imagem.getPixelReader();

        if (leitor == null) {
            throw new IOException(
                "Não foi possível acessar os pixels da capa."
            );
        }

        int largura = (int) Math.ceil(imagem.getWidth());
        int altura = (int) Math.ceil(imagem.getHeight());

        BufferedImage buffer = new BufferedImage(
            largura,
            altura,
            BufferedImage.TYPE_INT_ARGB
        );

        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                buffer.setRGB(
                    x,
                    y,
                    leitor.getArgb(x, y)
                );
            }
        }

        Files.createDirectories(DIRETORIO);

        Path destino = obterArquivo(materialId);

        Path temporario = Files.createTempFile(
            DIRETORIO,
            "capa-",
            ".tmp"
        );

        try {
            if (!ImageIO.write(buffer, "png", temporario.toFile())) {
                throw new IOException(
                    "Não foi possível codificar a capa em PNG."
                );
            }

            moverSubstituindo(temporario, destino);

        } finally {
            Files.deleteIfExists(temporario);
        }

        return Paths.get("dados", "capas")
            .resolve(materialId + ".png")
            .toString();
    }

    /**
     * Remove uma capa somente se estiver no diretório gerenciado.
     */
    public boolean remover(String caminhoCapa)
            throws IOException {

        if (caminhoCapa == null
                || caminhoCapa.trim().isEmpty()) {
            return false;
        }

        Path arquivo = Paths.get(caminhoCapa)
            .toAbsolutePath()
            .normalize();

        if (!arquivo.startsWith(DIRETORIO)
                || arquivo.equals(DIRETORIO)) {
            throw new IOException(
                "O arquivo informado não pertence ao diretório de capas."
            );
        }

        return Files.deleteIfExists(arquivo);
    }

    /**
     * Retorna o caminho físico gerenciado para um material.
     */
    public Path obterArquivo(int materialId) {
        if (materialId <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }

        return DIRETORIO.resolve(materialId + ".png");
    }

    /**
     * Substitui o destino usando movimento atômico quando disponível.
     */
    private void moverSubstituindo(
            Path origem,
            Path destino
    ) throws IOException {

        try {
            Files.move(
                origem,
                destino,
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            );

        } catch (AtomicMoveNotSupportedException erro) {

            Files.move(
                origem,
                destino,
                StandardCopyOption.REPLACE_EXISTING
            );
        }
    }
}
