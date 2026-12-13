
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import model.ItemAcervo;
import model.Leitor;
import model.Livro;

import persistence.ConexaoBanco;

import repository.AcervoRepositoryORMLite;
import repository.EmprestimoRepositoryORMLite;
import repository.LeitorRepositoryORMLite;
import repository.ReservaRepositoryORMLite;

import service.acervo.AcervoService;
import service.emprestimo.EmprestimoService;
import service.leitor.LeitorService;

public class TesteAtualizacaoPreservaIndisponibilidadeEmprestimo {

    public static void main(String[] args) throws Exception {
        executar();
    }

    public static void executar() throws Exception {

        Path arquivo = Files.createTempFile(
            "theoria-atualizacao-emprestado-",
            ".db"
        );

        try {
            try (ConexaoBanco banco = new ConexaoBanco(
                    arquivo.toString())) {

                LeitorRepositoryORMLite leitorRepository =
                    new LeitorRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                AcervoRepositoryORMLite acervoRepository =
                    new AcervoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                EmprestimoRepositoryORMLite emprestimoRepository =
                    new EmprestimoRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                ReservaRepositoryORMLite reservaRepository =
                    new ReservaRepositoryORMLite(
                        banco.getConnectionSource()
                    );

                LeitorService leitores = new LeitorService(
                    leitorRepository,
                    banco.getGerenciadorTransacao()
                );

                AcervoService acervo = new AcervoService(
                    acervoRepository,
                    banco.getGerenciadorTransacao()
                );

                EmprestimoService emprestimos =
                    new EmprestimoService(
                        emprestimoRepository,
                        leitorRepository,
                        acervoRepository,
                        reservaRepository,
                        banco.getGerenciadorTransacao()
                    );

                testarAtualizacaoDuranteEmprestimo(
                    leitores,
                    acervo,
                    emprestimos
                );
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }

        System.out.println();
        System.out.println(
            "TODOS OS TESTES DE INDISPONIBILIDADE PASSARAM!"
        );
    }

    private static void testarAtualizacaoDuranteEmprestimo(
            LeitorService leitores,
            AcervoService acervo,
            EmprestimoService emprestimos
    ) {

        Leitor leitor = leitores.cadastrar(
            "Leitor Atualizacao Emprestimo",
            "atualizacao.emprestimo@theoria.com"
        );

        Livro original = new Livro(
            "Livro Original",
            "Autor Original",
            2023,
            "9780000000921",
            250
        );

        Livro referenciaAntiga = (Livro) acervo.cadastrar(
            original
        );

        int id = referenciaAntiga.getId();

        verificar(
            referenciaAntiga.isDisponivel(),
            "O livro deveria começar disponível."
        );

        emprestimos.realizarEmprestimo(
            leitor.getId(),
            id,
            LocalDate.now()
        );

        Livro emprestado = (Livro) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError("Livro não encontrado.")
            );

        verificar(
            emprestado.isAtivo(),
            "O livro emprestado deveria continuar ativo."
        );

        verificar(
            !emprestado.isDisponivel(),
            "O livro deveria ficar indisponível após o empréstimo."
        );

        // A referência antiga ainda indica disponibilidade.
        verificar(
            referenciaAntiga.isDisponivel(),
            "A referência antiga deveria estar desatualizada."
        );

        referenciaAntiga.setTitulo("Livro Atualizado");
        referenciaAntiga.setAutor("Autor Atualizado");
        referenciaAntiga.setAnoPublicacao(2025);
        referenciaAntiga.setIsbn("9780000000922");
        referenciaAntiga.setNumeroPaginas(400);

        verificar(
            acervo.atualizar(referenciaAntiga),
            "A atualização deveria ser realizada."
        );

        Livro consultado = (Livro) acervo.buscarPorId(id)
            .orElseThrow(() ->
                new AssertionError("Livro atualizado não encontrado.")
            );

        verificar(
            "Livro Atualizado".equals(consultado.getTitulo()),
            "O novo título deveria ser persistido."
        );

        verificar(
            "Autor Atualizado".equals(consultado.getAutor()),
            "O novo autor deveria ser persistido."
        );

        verificar(
            consultado.getAnoPublicacao() == 2025,
            "O novo ano deveria ser persistido."
        );

        verificar(
            "9780000000922".equals(consultado.getIsbn()),
            "O novo ISBN deveria ser persistido."
        );

        verificar(
            consultado.getNumeroPaginas() == 400,
            "A quantidade de páginas deveria ser atualizada."
        );

        verificar(
            consultado.isAtivo(),
            "O livro deveria continuar ativo."
        );

        verificar(
            !consultado.isDisponivel(),
            "A atualização não deveria disponibilizar o livro emprestado."
        );

        verificar(
            emprestimos.listarEmprestimosAtivos().size() == 1,
            "O empréstimo deveria continuar ativo."
        );

        System.out.println("OK: livro emprestado.");
        System.out.println("OK: referência antiga desatualizada.");
        System.out.println("OK: dados do livro atualizados.");
        System.out.println("OK: livro permaneceu ativo.");
        System.out.println("OK: livro permaneceu indisponível.");
        System.out.println("OK: empréstimo permaneceu ativo.");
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
