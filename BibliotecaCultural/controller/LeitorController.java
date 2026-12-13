
package controller;

import java.util.List;
import java.util.Optional;

import model.Leitor;
import service.leitor.LeitorService;

/**
 * Controller responsável pelo gerenciamento de leitores.
 *
 * Encaminha as operações para LeitorService,
 * sem implementar regras de negócio.
 */
public class LeitorController {

    private final LeitorService leitorService;

    public LeitorController(LeitorService leitorService) {

        if (leitorService == null) {
            throw new IllegalArgumentException(
                "O serviço de leitores é obrigatório."
            );
        }

        this.leitorService = leitorService;
    }

    public Leitor cadastrar(String nome, String email) {
        return leitorService.cadastrar(nome, email);
    }

    public Optional<Leitor> buscarPorId(int id) {
        return leitorService.buscarPorId(id);
    }

    public Optional<Leitor> buscarPorEmail(String email) {
        return leitorService.buscarPorEmail(email);
    }

    public List<Leitor> listarTodos() {
        return leitorService.listarTodos();
    }

    public List<Leitor> listarAtivos() {
        return leitorService.listarAtivos();
    }

    public boolean atualizar(Leitor leitor) {
        return leitorService.atualizar(leitor);
    }

    public boolean inativar(int leitorId) {
        return leitorService.inativar(leitorId);
    }
}
