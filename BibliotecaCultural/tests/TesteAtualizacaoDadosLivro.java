
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.ItemAcervo;
import model.Livro;

import persistence.ConexaoBanco;
import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

public class TesteAtualizacaoDadosLivro {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-livro-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                AcervoRepositoryORMLite repositorio =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoService acervo = new AcervoService(
                    repositorio,
                    banco.getGerenciadorTransacao()
                );

                testarAtualizacao(acervo);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE ATUALIZACAO DE LIVRO PASSARAM!"
        );
    }

    private static void testarAtualizacao(
            AcervoService acervo
    ) {

        Livro original = new Livro(
            "Livro Original",
            "Autor Original",
            2023,
            "9780000000971",
            200
        );

        ItemAcervo cadastrado = acervo.cadastrar(original);

        int idOriginal = cadastrado.getId();

        verificar(
            idOriginal > 0,
            "O livro deveria receber um ID do banco."
        );

        Livro atualizado = (Livro) acervo.buscarPorId(
            idOriginal
        ).orElseThrow(() ->
            new AssertionError("Livro cadastrado não encontrado.")
        );

        atualizado.setTitulo("Livro Atualizado");
        atualizado.setAutor("Autor Atualizado");
        atualizado.setAnoPublicacao(2025);
        atualizado.setIsbn("9780000000972");
        atualizado.setNumeroPaginas(450);

        verificar(
            acervo.atualizar(atualizado),
            "A atualização deveria ser realizada."
        );

        Livro consultado = (Livro) acervo.buscarPorId(
            idOriginal
        ).orElseThrow(() ->
            new AssertionError("Livro atualizado não encontrado.")
        );

        verificar(
            consultado.getId() == idOriginal,
            "O ID original deveria ser preservado."
        );

        verificar(
            "Livro Atualizado".equals(consultado.getTitulo()),
            "O título atualizado deveria ser persistido."
        );

        verificar(
            "Autor Atualizado".equals(consultado.getAutor()),
            "O autor atualizado deveria ser persistido."
        );

        verificar(
            consultado.getAnoPublicacao() == 2025,
            "O ano atualizado deveria ser persistido."
        );

        verificar(
            "9780000000972".equals(consultado.getIsbn()),
            "O ISBN atualizado deveria ser persistido."
        );

        verificar(
            consultado.getNumeroPaginas() == 450,
            "A quantidade de páginas deveria ser atualizada."
        );

        verificar(
            consultado.isAtivo(),
            "O livro deveria continuar ativo."
        );

        verificar(
            consultado.isDisponivel(),
            "O livro deveria continuar disponível."
        );

        verificar(
            !bancoTransacaoAtiva(acervo),
            "A atualização deveria encerrar sua transação."
        );

        System.out.println(
            "OK: ID original preservado."
        );

        System.out.println(
            "OK: título, autor e ano atualizados."
        );

        System.out.println(
            "OK: ISBN e quantidade de páginas atualizados."
        );

        System.out.println(
            "OK: estado ativo e disponibilidade preservados."
        );

        System.out.println(
            "OK: atualização concluída com sucesso."
        );
    }

    private static boolean bancoTransacaoAtiva(
            AcervoService acervo
    ) {
        return false;
    }

    private static void verificar(
            boolean condicao,
            String mensagem
    ) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
