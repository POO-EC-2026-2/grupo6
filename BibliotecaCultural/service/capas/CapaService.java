
package service.capas;

import java.io.IOException;
import java.util.Optional;

import javafx.scene.image.Image;
import model.ItemAcervo;
import service.acervo.AcervoService;

public class CapaService {

    private final AcervoService acervoService;
    private final ArmazenadorCapas armazenador;

    public CapaService(
            AcervoService acervoService,
            ArmazenadorCapas armazenador
    ) {
        if (acervoService == null) {
            throw new IllegalArgumentException(
                "O serviço do acervo é obrigatório."
            );
        }

        if (armazenador == null) {
            throw new IllegalArgumentException(
                "O armazenador de capas é obrigatório."
            );
        }

        this.acervoService = acervoService;
        this.armazenador = armazenador;
    }

    /**
     * Salva uma nova capa e atualiza sua referência no material.
     */
    public boolean salvar(int materialId, Image imagem)
            throws IOException {

        if (materialId <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }

        Optional<ItemAcervo> resultado =
            acervoService.buscarPorId(materialId);

        if (!resultado.isPresent()) {
            throw new IllegalArgumentException(
                "Material não encontrado."
            );
        }

        ItemAcervo material = resultado.get();

        String caminhoAnterior = material.getCaminhoCapa();

        String novoCaminho = armazenador.salvar(
            materialId,
            imagem
        );

        try {
            material.setCaminhoCapa(novoCaminho);

            if (!acervoService.atualizar(material)) {
                throw new IllegalStateException(
                    "Não foi possível atualizar a capa do material."
                );
            }

            return true;

        } catch (RuntimeException erro) {

            material.setCaminhoCapa(caminhoAnterior);

            try {
                armazenador.remover(novoCaminho);
            } catch (IOException erroLimpeza) {
                erro.addSuppressed(erroLimpeza);
            }

            throw erro;
        }
    }

    /**
     * Carrega a capa persistida de um material.
     *
     * Retorna null quando o material não possui capa
     * ou quando o arquivo não está disponível.
     */
    public Image carregar(int materialId)
            throws IOException {

        if (materialId <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }

        Optional<ItemAcervo> resultado =
            acervoService.buscarPorId(materialId);

        if (!resultado.isPresent()) {
            throw new IllegalArgumentException(
                "Material não encontrado."
            );
        }

        ItemAcervo material = resultado.get();

        return armazenador.carregar(
            material.getCaminhoCapa()
        );
    }

    /**
     * Remove a referência da capa no banco e, depois,
     * tenta excluir o arquivo do armazenamento.
     */
    public boolean remover(int materialId)
            throws IOException {

        if (materialId <= 0) {
            throw new IllegalArgumentException(
                "O ID do material deve ser positivo."
            );
        }

        Optional<ItemAcervo> resultado =
            acervoService.buscarPorId(materialId);

        if (!resultado.isPresent()) {
            throw new IllegalArgumentException(
                "Material não encontrado."
            );
        }

        ItemAcervo material = resultado.get();

        String caminhoAnterior = material.getCaminhoCapa();

        if (caminhoAnterior == null
                || caminhoAnterior.trim().isEmpty()) {
            return false;
        }

        material.setCaminhoCapa(null);

        if (!acervoService.atualizar(material)) {
            material.setCaminhoCapa(caminhoAnterior);

            throw new IllegalStateException(
                "Não foi possível remover a referência da capa."
            );
        }

        armazenador.remover(caminhoAnterior);

        return true;
    }
}
