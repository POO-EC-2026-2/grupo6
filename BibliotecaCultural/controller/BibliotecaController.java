
package controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Emprestimo;
import model.ItemAcervo;
import model.Leitor;
import model.Reserva;

public class BibliotecaController {

    private final CatalogoController catalogoController;
    private final LeitorController leitorController;
    private final CirculacaoController circulacaoController;

    public BibliotecaController(
            CatalogoController catalogoController,
            LeitorController leitorController,
            CirculacaoController circulacaoController
    ) {

        if (catalogoController == null
                || leitorController == null
                || circulacaoController == null) {
            throw new IllegalArgumentException(
                "Todos os controllers são obrigatórios."
            );
        }

        this.catalogoController = catalogoController;
        this.leitorController = leitorController;
        this.circulacaoController = circulacaoController;
    }

    // CATÁLOGO

    public String cadastrarLivro(
            int id, String titulo, String autor,
            int ano, String isbn, int paginas
    ) {
        return catalogoController.cadastrarLivro(
            id, titulo, autor, ano, isbn, paginas
        );
    }

    public ItemAcervo cadastrarLivroRetornandoMaterial(
            int id, String titulo, String autor,
            int ano, String isbn, int paginas
    ) {
        return catalogoController.cadastrarLivroRetornandoMaterial(
            id, titulo, autor, ano, isbn, paginas
        );
    }

    public String cadastrarMangaHQ(
            int id, String titulo, String autor,
            int ano, int volume, String editora, String tipo
    ) {
        return catalogoController.cadastrarMangaHQ(
            id, titulo, autor, ano, volume, editora, tipo
        );
    }

    public ItemAcervo cadastrarMangaHQRetornandoMaterial(
            int id, String titulo, String autor,
            int ano, int volume, String editora, String tipo
    ) {
        return catalogoController.cadastrarMangaHQRetornandoMaterial(
            id, titulo, autor, ano, volume, editora, tipo
        );
    }

    public ArrayList<ItemAcervo> consultarAcervo() {
        return catalogoController.consultarAcervo();
    }

    public ArrayList<ItemAcervo> pesquisarMaterial(String termo) {
        return catalogoController.pesquisarMaterial(termo);
    }

    public boolean atualizarMaterial(ItemAcervo item) {
        return catalogoController.atualizarMaterial(item);
    }

    public boolean removerMaterial(int id) {
        return catalogoController.removerMaterial(id);
    }

    public int calcularPrazo(int id) {
        return catalogoController.calcularPrazo(id);
    }

    // LEITORES

    public Leitor cadastrarLeitor(String nome, String email) {
        return leitorController.cadastrar(nome, email);
    }

    public Optional<Leitor> buscarLeitorPorId(int id) {
        return leitorController.buscarPorId(id);
    }

    public Optional<Leitor> buscarLeitorPorEmail(String email) {
        return leitorController.buscarPorEmail(email);
    }

    public List<Leitor> listarLeitores() {
        return leitorController.listarTodos();
    }

    public List<Leitor> listarLeitoresAtivos() {
        return leitorController.listarAtivos();
    }

    public boolean atualizarLeitor(Leitor leitor) {
        return leitorController.atualizar(leitor);
    }

    public boolean inativarLeitor(int leitorId) {
        return leitorController.inativar(leitorId);
    }

    // EMPRÉSTIMOS

    public Emprestimo realizarEmprestimo(
            int leitorId,
            int materialId,
            LocalDate dataEmprestimo
    ) {
        return circulacaoController.realizarEmprestimo(
            leitorId, materialId, dataEmprestimo
        );
    }

    public Emprestimo registrarDevolucao(
            int emprestimoId,
            LocalDate dataDevolucao
    ) {
        return circulacaoController.registrarDevolucao(
            emprestimoId, dataDevolucao
        );
    }

    public Emprestimo renovarEmprestimo(
            int emprestimoId,
            LocalDate novaDataPrevista
    ) {
        return circulacaoController.renovarEmprestimo(
            emprestimoId, novaDataPrevista
        );
    }

    public Optional<Emprestimo> buscarEmprestimoPorId(int id) {
        return circulacaoController.buscarEmprestimoPorId(id);
    }

    public List<Emprestimo> listarEmprestimosPorLeitor(int leitorId) {
        return circulacaoController.listarEmprestimosPorLeitor(leitorId);
    }

    public List<Emprestimo> listarEmprestimosAtivos() {
        return circulacaoController.listarEmprestimosAtivos();
    }

    public List<Emprestimo> listarEmprestimosAtrasados(
            LocalDate dataReferencia
    ) {
        return circulacaoController.listarEmprestimosAtrasados(
            dataReferencia
        );
    }

    public List<Emprestimo> consultarHistoricoPorLeitor(int leitorId) {
        return circulacaoController.consultarHistoricoPorLeitor(leitorId);
    }

    public List<Emprestimo> consultarHistoricoPorMaterial(int materialId) {
        return circulacaoController.consultarHistoricoPorMaterial(materialId);
    }

    // RESERVAS

    public Reserva realizarReserva(
            int leitorId,
            int materialId,
            LocalDate dataSolicitacao
    ) {
        return circulacaoController.realizarReserva(
            leitorId, materialId, dataSolicitacao
        );
    }

    public void cancelarReserva(int reservaId) {
        circulacaoController.cancelarReserva(reservaId);
    }

    public Optional<Reserva> buscarReservaPorId(int id) {
        return circulacaoController.buscarReservaPorId(id);
    }

    public List<Reserva> listarReservasPorLeitor(int leitorId) {
        return circulacaoController.listarReservasPorLeitor(leitorId);
    }

    public List<Reserva> listarReservasPorMaterial(int materialId) {
        return circulacaoController.listarReservasPorMaterial(materialId);
    }

    public List<Reserva> consultarFila(int materialId) {
        return circulacaoController.consultarFila(materialId);
    }

    public Optional<Reserva> consultarProximaReserva(int materialId) {
        return circulacaoController.consultarProximaReserva(materialId);
    }
}
