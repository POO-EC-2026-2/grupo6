
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;

import model.ItemAcervo;
import model.Livro;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;

import service.acervo.AcervoService;

public class TesteInativacaoRepetidaMaterial {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-inativacao-repetida-",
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

                testarInativacaoRepetida(banco, acervo);
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE INATIVACAO REPETIDA PASSARAM!"
        );
    }

    private static void testarInativacaoRepetida(
            ConexaoBanco banco,
            AcervoService acervo
    ) throws Exception {

        Livro livro = new Livro(
            "Livro Inativacao Repetida",
            "Autor de Teste",
            2022,
            "9780000000888",
            200
        );

        ItemAcervo cadastrado = acervo.cadastrar(livro);
        int id = cadastrado.getId();

        verificar(id > 0,
            "O material deveria ter sido cadastrado.");

        verificar(cadastrado.isAtivo(),
            "O material deveria iniciar ativo.");

        boolean primeiraInativacao = acervo.inativar(id);

        verificar(primeiraInativacao,
            "A primeira inativação deveria retornar true.");

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação da primeira inativação deveria terminar."
        );

        boolean segundaInativacao = acervo.inativar(id);

        verificar(!segundaInativacao,
            "A segunda inativação deveria retornar false.");

        verificar(
            !banco.getGerenciadorTransacao().isTransacaoAtiva(),
            "A transação da segunda inativação deveria terminar."
        );

        boolean materialInexistente = acervo.inativar(999999);

        verificar(!materialInexistente,
            "A inativação de material inexistente deveria retornar false.");

        Optional<ItemAcervo> resultado =
            acervo.buscarPorId(id);

        verificar(resultado.isPresent(),
            "O material não deveria ser apagado.");

        ItemAcervo preservado = resultado.get();

        verificar(!preservado.isAtivo(),
            "O material deveria continuar inativo.");

        verificar(!preservado.isDisponivel(),
            "O material deveria continuar indisponível.");

        verificar(preservado instanceof Livro,
            "O material deveria continuar sendo um livro.");

        verificar(
            "9780000000888".equals(
                ((Livro) preservado).getIsbn()
            ),
            "O ISBN deveria permanecer preservado."
        );

        verificarRegistroBanco(banco, id);

        System.out.println(
            "OK: primeira inativação concluída."
        );

        System.out.println(
            "OK: segunda inativação não alterou o material."
        );

        System.out.println(
            "OK: material inexistente tratado corretamente."
        );

        System.out.println(
            "OK: registro e dados específicos preservados."
        );

        System.out.println(
            "OK: transações encerradas corretamente."
        );
    }

    private static void verificarRegistroBanco(
            ConexaoBanco banco,
            int id
    ) throws Exception {

        String sql =
            "SELECT ativo, disponivel "
            + "FROM material WHERE id = " + id;

        try (Statement st =
                banco.getConexaoJdbc().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            verificar(rs.next(),
                "O registro deveria continuar no banco.");

            verificar(rs.getInt("ativo") == 0,
                "O campo ativo deveria continuar em 0.");

            verificar(rs.getInt("disponivel") == 0,
                "O campo disponivel deveria continuar em 0.");

            verificar(!rs.next(),
                "Deveria existir somente um registro para o ID.");
        }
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
