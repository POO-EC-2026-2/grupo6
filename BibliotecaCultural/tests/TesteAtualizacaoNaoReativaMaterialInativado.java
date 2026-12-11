
package tests;

import java.nio.file.Files;
import java.nio.file.Path;

import model.Livro;

import persistence.ConexaoBanco;
import repository.AcervoRepositoryORMLite;
import service.acervo.AcervoService;

public class TesteAtualizacaoNaoReativaMaterialInativado {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-nao-reativar-material-",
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

                testarAtualizacaoDeMaterialInativado(acervo);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE PROTECAO CONTRA REATIVACAO PASSARAM!"
        );
    }

    private static void testarAtualizacaoDeMaterialInativado(
            AcervoService acervo
    ) {

        Livro original = new Livro(
            "Livro Original",
            "Autor Original",
            2023,
            "9780000000981",
            250
        );

        Livro referenciaAntiga = (Livro) acervo.cadastrar(
            original
        );

        int id = referenciaAntiga.getId();

        verificar(
            id > 0,
            "O livro deveria receber um ID válido."
        );

        verificar(
            referenciaAntiga.isAtivo(),
            "A referência inicial deveria estar ativa."
        );

        verificar(
            referenciaAntiga.isDisponivel(),
            "A referência inicial deveria estar disponível."
        );

        verificar(
            acervo.inativar(id),
            "A inativação deveria ser realizada."
        );

        Livro inativado = (Livro) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError(
                    "O livro inativado deveria continuar cadastrado."
                )
            );

        verificar(
            !inativado.isAtivo(),
            "O livro deveria estar inativo após a inativação."
        );

        verificar(
            !inativado.isDisponivel(),
            "O livro deveria estar indisponível após a inativação."
        );

        // A referência antiga continua marcada como ativa.
        verificar(
            referenciaAntiga.isAtivo(),
            "A referência antiga deveria continuar desatualizada."
        );

        // Simula uma atualização feita com dados antigos.
        referenciaAntiga.setTitulo("Livro Atualizado");

        verificar(
            acervo.atualizar(referenciaAntiga),
            "A atualização deveria ser executada."
        );

        Livro consultado = (Livro) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError(
                    "O livro deveria continuar cadastrado."
                )
            );

        verificar(
            !consultado.isAtivo(),
            "A atualização não deveria reativar o livro."
        );

        verificar(
            !consultado.isDisponivel(),
            "A atualização não deveria disponibilizar o livro."
        );

        verificar(
            "Livro Atualizado".equals(consultado.getTitulo()),
            "O novo título deveria ser persistido."
        );

        verificar(
            consultado.getId() == id,
            "O ID original deveria ser preservado."
        );

        System.out.println("OK: livro cadastrado.");
        System.out.println("OK: livro inativado.");
        System.out.println("OK: referência antiga mantida.");
        System.out.println("OK: atualização realizada.");
        System.out.println("OK: livro permaneceu inativo.");
        System.out.println("OK: livro permaneceu indisponível.");
        System.out.println("OK: dados atualizados e ID preservado.");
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
