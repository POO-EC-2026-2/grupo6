
package service.capas;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import javax.imageio.ImageIO;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;

public class ArmazenadorCapas {

    private static final Path DIRETORIO =
        Paths.get("dados", "capas")
            .toAbsolutePath()
            .normalize();

    private static final int LARGURA_MAXIMA = 10000;
    private static final int ALTURA_MAXIMA = 10000;
    private static final long PIXELS_MAXIMOS = 20000000L;

    public ArmazenadorCapas() {
    }

    /**
     * Salva uma nova versão da capa em PNG.
     */
    public String salvar(int materialId, Image imagem)
            throws IOException {

        if (materialId <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }

        if (imagem == null || imagem.isError()) {
            throw new IOException(
                "A imagem da capa é inválida."
            );
        }

        double larguraOriginal = imagem.getWidth();
        double alturaOriginal = imagem.getHeight();

        if (Double.isNaN(larguraOriginal)
                || Double.isInfinite(larguraOriginal)
                || Double.isNaN(alturaOriginal)
                || Double.isInfinite(alturaOriginal)
                || larguraOriginal <= 0
                || alturaOriginal <= 0) {
            throw new IOException(
                "As dimensões da imagem são inválidas."
            );
        }

        double larguraArredondada = Math.ceil(larguraOriginal);
        double alturaArredondada = Math.ceil(alturaOriginal);

        if (larguraArredondada > LARGURA_MAXIMA
                || alturaArredondada > ALTURA_MAXIMA) {
            throw new IOException(
                "A capa excede as dimensões máximas permitidas."
            );
        }

        int largura = (int) larguraArredondada;
        int altura = (int) alturaArredondada;

        long quantidadePixels = (long) largura * altura;

        if (quantidadePixels > PIXELS_MAXIMOS) {
            throw new IOException(
                "A capa excede a quantidade máxima de pixels permitida."
            );
        }

        PixelReader leitor = imagem.getPixelReader();

        if (leitor == null) {
            throw new IOException(
                "Não foi possível acessar os pixels da capa."
            );
        }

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

        Path diretorioReal = DIRETORIO.toRealPath();

        if (!Files.isDirectory(diretorioReal)) {
            throw new IOException(
                "O diretório de capas não é válido."
            );
        }

        String nomeArquivo =
            materialId + "-" + UUID.randomUUID() + ".png";

        Path destino = DIRETORIO.resolve(nomeArquivo)
            .normalize();

        if (!destino.startsWith(DIRETORIO)
                || destino.equals(DIRETORIO)) {
            throw new IOException(
                "Caminho de armazenamento inválido."
            );
        }

        Path temporario = Files.createTempFile(
            diretorioReal,
            "capa-",
            ".tmp"
        );

        try {
            if (!ImageIO.write(
                    buffer,
                    "png",
                    temporario.toFile()
            )) {
                throw new IOException(
                    "Não foi possível codificar a capa em PNG."
                );
            }

            moverSubstituindo(temporario, destino);

            Path destinoReal = destino.toRealPath();

            if (!destinoReal.startsWith(diretorioReal)
                    || destinoReal.equals(diretorioReal)) {
                Files.deleteIfExists(destino);

                throw new IOException(
                    "O arquivo salvo está fora do diretório de capas."
                );
            }

        } finally {
            Files.deleteIfExists(temporario);
        }

        return Paths.get("dados", "capas")
            .resolve(nomeArquivo)
            .toString();
    }

    /**
     * Recupera uma capa armazenada no diretório gerenciado.
     */
    public Image carregar(String caminhoCapa)
            throws IOException {

        Path arquivo = resolverArquivoGerenciado(caminhoCapa);

        if (arquivo == null) {
            return null;
        }

        Image imagem = new Image(
            arquivo.toUri().toString(),
            false
        );

        if (imagem.isError()
                || imagem.getWidth() <= 0
                || imagem.getHeight() <= 0) {
            throw new IOException(
                "Não foi possível carregar a imagem armazenada."
            );
        }

        return imagem;
    }

    /**
     * Remove uma capa somente se estiver no diretório gerenciado.
     */
    public boolean remover(String caminhoCapa)
            throws IOException {

        Path arquivo = resolverArquivoGerenciado(caminhoCapa);

        if (arquivo == null) {
            return false;
        }

        return Files.deleteIfExists(arquivo);
    }

    /**
     * Valida o caminho e garante que o destino real permaneça
     * dentro do diretório gerenciado de capas.
     */
    private Path resolverArquivoGerenciado(String caminhoCapa)
            throws IOException {

        if (caminhoCapa == null
                || caminhoCapa.trim().isEmpty()) {
            return null;
        }

        Path arquivo;

        try {
            arquivo = Paths.get(caminhoCapa)
                .toAbsolutePath()
                .normalize();

        } catch (RuntimeException ex) {
            throw new IOException(
                "O caminho da capa é inválido.",
                ex
            );
        }

        if (!arquivo.startsWith(DIRETORIO)
                || arquivo.equals(DIRETORIO)) {
            throw new IOException(
                "O arquivo informado não pertence ao diretório de capas."
            );
        }

        if (!Files.exists(
                arquivo,
                LinkOption.NOFOLLOW_LINKS
        )) {
            return null;
        }

        if (Files.isSymbolicLink(arquivo)) {
            throw new IOException(
                "Links simbólicos não são permitidos para capas."
            );
        }

        Path diretorioReal;

        try {
            diretorioReal = DIRETORIO.toRealPath();

        } catch (IOException ex) {
            throw new IOException(
                "Não foi possível validar o diretório de capas.",
                ex
            );
        }

        Path arquivoReal = arquivo.toRealPath();

        if (!arquivoReal.startsWith(diretorioReal)
                || arquivoReal.equals(diretorioReal)) {
            throw new IOException(
                "O arquivo informado está fora do diretório de capas."
            );
        }

        if (!Files.isRegularFile(arquivoReal)
                || !Files.isReadable(arquivoReal)) {
            return null;
        }

        return arquivoReal;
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
