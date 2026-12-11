
package persistence;

import model.ItemAcervo;
import model.Livro;
import model.MangaHQs;

/**
 * Converte os registros de persistência em objetos de domínio
 * e objetos de domínio em registros de persistência.
 */
public final class MaterialMapper {

    private MaterialMapper() {
    }

    /**
     * Converte os registros persistidos em um objeto de domínio.
     */
    public static ItemAcervo paraDominio(
            MaterialRegistro material,
            LivroRegistro livro,
            MangaHQRegistro mangaHQ
    ) {
        if (material == null) {
            throw new IllegalArgumentException(
                "Registro de material não pode ser nulo."
            );
        }

        String tipo = material.getTipoMaterial();

        if (MaterialRegistro.TIPO_LIVRO.equals(tipo)) {

            if (livro == null || mangaHQ != null) {
                throw new IllegalStateException(
                    "Registros específicos de livro inconsistentes."
                );
            }

            if (livro.getMaterial() == null
                    || livro.getMaterial().getId() != material.getId()) {
                throw new IllegalStateException(
                    "O registro do livro não corresponde ao material."
                );
            }

            return new Livro(
                material.getId(),
                material.getTitulo(),
                material.getAutor(),
                material.getAnoPublicacao(),
                material.isDisponivel(),
                material.isAtivo(),
                material.getCaminhoCapa(),
                livro.getIsbn(),
                livro.getNumeroPaginas()
            );
        }

        if (MaterialRegistro.TIPO_MANGA_HQ.equals(tipo)) {

            if (mangaHQ == null || livro != null) {
                throw new IllegalStateException(
                    "Registros específicos de mangá/HQ inconsistentes."
                );
            }

            if (mangaHQ.getMaterial() == null
                    || mangaHQ.getMaterial().getId() != material.getId()) {
                throw new IllegalStateException(
                    "O registro de mangá/HQ não corresponde ao material."
                );
            }

            return new MangaHQs(
                material.getId(),
                material.getTitulo(),
                material.getAutor(),
                material.getAnoPublicacao(),
                material.isDisponivel(),
                material.isAtivo(),
                material.getCaminhoCapa(),
                mangaHQ.getVolume(),
                mangaHQ.getEditora(),
                mangaHQ.getTipo()
            );
        }

        throw new IllegalStateException(
            "Tipo de material persistido desconhecido: " + tipo
        );
    }

    /**
     * Cria o registro principal a partir de um objeto de domínio.
     * O ID será gerado pelo banco de dados.
     */
    public static MaterialRegistro paraRegistro(
            ItemAcervo item
    ) {
        if (item == null) {
            throw new IllegalArgumentException(
                "Material não pode ser nulo."
            );
        }

        String tipo;

        if (item instanceof Livro) {
            tipo = MaterialRegistro.TIPO_LIVRO;
        } else if (item instanceof MangaHQs) {
            tipo = MaterialRegistro.TIPO_MANGA_HQ;
        } else {
            throw new IllegalArgumentException(
                "Tipo de material não suportado."
            );
        }

        return new MaterialRegistro(
            item.getTitulo(),
            item.getAutor(),
            item.getAnoPublicacao(),
            tipo,
            item.isDisponivel(),
            item.isAtivo(),
            item.getCaminhoCapa()
        );
    }

    /**
     * Cria o registro específico de livro.
     */
    public static LivroRegistro paraRegistroLivro(
            Livro livro,
            MaterialRegistro material
    ) {
        if (livro == null) {
            throw new IllegalArgumentException(
                "Livro não pode ser nulo."
            );
        }

        return new LivroRegistro(
            material,
            livro.getIsbn(),
            livro.getNumeroPaginas()
        );
    }

    /**
     * Cria o registro específico de mangá/HQ.
     */
    public static MangaHQRegistro paraRegistroMangaHQ(
            MangaHQs mangaHQ,
            MaterialRegistro material
    ) {
        if (mangaHQ == null) {
            throw new IllegalArgumentException(
                "Mangá/HQ não pode ser nulo."
            );
        }

        return new MangaHQRegistro(
            material,
            mangaHQ.getVolume(),
            mangaHQ.getEditora(),
            mangaHQ.getTipo()
        );
    }
}
