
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

        } catch (RuntimeException erro) {

            material.setCaminhoCapa(caminhoAnterior);

            try {
                armazenador.remover(novoCaminho);

            } catch (IOException | RuntimeException erroLimpeza) {
                erro.addSuppressed(erroLimpeza);
            }

            throw erro;
        }

        removerArquivoAntigo(caminhoAnterior, novoCaminho);

        return true;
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

        removerArquivoAntigo(caminhoAnterior, null);

        return true;
    }

    /**
     * Remove um arquivo antigo somente depois que a referência
     * principal já foi atualizada no banco.
     *
     * Falhas de limpeza não invalidam uma operação já persistida.
     */
    private void removerArquivoAntigo(
            String caminhoAnterior,
            String caminhoAtual
    ) {

        if (caminhoAnterior == null
                || caminhoAnterior.trim().isEmpty()
                || caminhoAnterior.equals(caminhoAtual)) {
            return;
        }

        try {
            armazenador.remover(caminhoAnterior);

        } catch (IOException | RuntimeException erroLimpeza) {
            // A referência já foi atualizada no banco.
            // A falha de limpeza não deve desfazer a operação.
        }
    }
}
