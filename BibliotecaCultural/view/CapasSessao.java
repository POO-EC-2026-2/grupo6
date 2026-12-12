
package view;

import java.io.File;
import service.capas.ResultadoCapa;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import model.ItemAcervo;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public final class CapasSessao {

    private static final Map<Integer, Image> capas = new HashMap<>();
    private static final int LIMITE_BYTES = 10 * 1024 * 1024;

    private CapasSessao() {
    }

    public static void importar(int id, File arquivo)
    throws IOException {
        if (arquivo == null || !arquivo.isFile()) {
            throw new IOException("Arquivo inválido.");
        }

        byte[] dados;

        try (InputStream entrada = Files.newInputStream(arquivo.toPath())) {
            dados = entrada.readNBytes(LIMITE_BYTES + 1);
        }

        if (dados.length > LIMITE_BYTES) {
            throw new IOException("A imagem deve ter até 10 MB.");
        }

        if (!formatoValido(dados)) {
            throw new IOException("Selecione uma imagem PNG ou JPEG válida.");
        }

        Image imagem = new Image(
            new ByteArrayInputStream(dados),
            420,
            630,
            true,
            true
        );

        definir(id, imagem);
    }

    public static Image carregarLocal(File arquivo) throws IOException {
        if (arquivo == null || !arquivo.isFile()) {
            throw new IOException("Arquivo inválido.");
        }
    
        byte[] dados;

        try (InputStream entrada = Files.newInputStream(arquivo.toPath())) {
            dados = entrada.readNBytes(LIMITE_BYTES + 1);
        }

        if (dados.length > LIMITE_BYTES) {
            throw new IOException("A imagem deve ter até 10 MB.");
        }

        if (!formatoValido(dados)) {
            throw new IOException("Selecione uma imagem PNG ou JPEG válida.");
        }
    
        Image imagem = new Image(new ByteArrayInputStream(dados), 420, 630, true, true);

        if (imagem.isError() || imagem.getWidth() <= 0 || imagem.getHeight() <= 0) {
            throw new IOException("Não foi possível carregar a capa.");
        }

        return imagem;
    }

    private static final Map<Integer, ResultadoCapa> capasOnline =
        new HashMap<>();

    public static void definir(int id, Image imagem) throws IOException {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID deve ser positivo.");
        }

        if (imagem == null
                || imagem.isError()
                || imagem.getWidth() <= 0
                || imagem.getHeight() <= 0) {
            throw new IOException("Não foi possível carregar a capa.");
        }

        capas.put(id, imagem);
        capasOnline.remove(id);
    }

    private static boolean formatoValido(byte[] dados) {
        boolean jpeg = dados.length >= 3
            && (dados[0] & 0xFF) == 0xFF
            && (dados[1] & 0xFF) == 0xD8
            && (dados[2] & 0xFF) == 0xFF;

        int[] assinaturaPng = {
            0x89, 0x50, 0x4E, 0x47,
            0x0D, 0x0A, 0x1A, 0x0A
        };

        boolean png = dados.length >= assinaturaPng.length;

        if (png) {
            for (int i = 0; i < assinaturaPng.length; i++) {
                if ((dados[i] & 0xFF) != assinaturaPng[i]) {
                    png = false;
                    break;
                }
            }
        }

        return jpeg || png;
    }

    public static boolean possuiCapa(int id) {
        return capas.containsKey(id);
    }

    public static Image obterImagem(int id) {
        return capas.get(id);
    }

    public static boolean remover(int id) {
        capasOnline.remove(id);
        return capas.remove(id) != null;
    }

    public static void limpar() {
        capas.clear();
        capasOnline.clear();
    }

    public static StackPane criarVisual(
            ItemAcervo material,
            double largura,
            double altura
    ) {
        StackPane capa = new StackPane();

        capa.setMinSize(largura, altura);
        capa.setPrefSize(largura, altura);
        capa.setMaxSize(largura, altura);

        String categoria = CardMaterial.obterCategoria(material);
        String cor = "#344D3B";

        if ("Mangá".equals(categoria)) {
            cor = "#65523D";
        } else if ("HQ".equals(categoria)) {
            cor = "#454C64";
        }

        capa.setStyle(
            "-fx-background-color: " + cor + ";"
            + "-fx-background-radius: 10;"
        );

        Image imagem = capas.get(material.getId());

        if (imagem != null) {
            ImageView visual = new ImageView(imagem);

            visual.setFitWidth(largura);
            visual.setFitHeight(altura);
            visual.setPreserveRatio(true);
            visual.setSmooth(true);

            capa.getChildren().add(visual);
        } else {
            String titulo = material.getTitulo();

            String inicial = titulo.isEmpty()
                ? "?"
                : titulo.substring(0, 1).toUpperCase(Locale.ROOT);

            Label simbolo = new Label(inicial);

            simbolo.setStyle(
                "-fx-font-family: Georgia;"
                + "-fx-font-size: 62px;"
                + "-fx-text-fill: #B9CAA7;"
            );

            capa.getChildren().add(simbolo);
        }

        return capa;
    }

    public static boolean proporcaoIdeal(int id) {
        Image imagem = capas.get(id);

        if (imagem == null || imagem.getHeight() <= 0) {
            return false;
        }

        double proporcao = imagem.getWidth() / imagem.getHeight();
        double ideal = 2.0 / 3.0;
        double tolerancia = ideal * 0.10;

        return Math.abs(proporcao - ideal) <= tolerancia;
    }

    public static void definirOnline(
            int id,
            Image imagem,
            ResultadoCapa resultado
    ) throws IOException {
        if (resultado == null) {
            throw new IOException("Resultado de capa inválido.");
        }

        definir(id, imagem);
        capasOnline.put(id, resultado);
    }

    public static String obterOrigem(int id) {
        if (!capas.containsKey(id)) {
            return "Nenhuma capa";
        }

        ResultadoCapa resultado = capasOnline.get(id);

        return resultado == null
            ? "Local"
            : resultado.getOrigem();
    }

    public static ResultadoCapa obterResultadoOnline(int id) {
        return capasOnline.get(id);
    }
}
