
package persistence;

import model.Emprestimo;
import model.ItemAcervo;

/**
 * Converte registros de empréstimo entre persistência e domínio.
 */
public final class EmprestimoMapper {

    private EmprestimoMapper() {
    }

    /**
     * Reconstrói um empréstimo de domínio.
     *
     * O material deve ser previamente reconstruído pelo MaterialMapper.
     */
    public static Emprestimo paraDominio(
            EmprestimoRegistro registro,
            ItemAcervo material
    ) {
        if (registro == null) {
            throw new IllegalArgumentException(
                "Registro de empréstimo não pode ser nulo."
            );
        }

        if (material == null) {
            throw new IllegalArgumentException(
                "Material do empréstimo não pode ser nulo."
            );
        }

        if (registro.getId() <= 0) {
            throw new IllegalStateException(
                "ID do empréstimo persistido é inválido."
            );
        }

        if (registro.getMaterial() == null
                || registro.getMaterial().getId() != material.getId()) {
            throw new IllegalStateException(
                "O material informado não corresponde ao empréstimo."
            );
        }

        return new Emprestimo(
            registro.getId(),
            registro.getLeitor(),
            material,
            registro.getDataEmprestimo(),
            registro.getDataPrevistaDevolucao(),
            registro.getDataDevolucao(),
            registro.getStatus(),
            registro.getQuantidadeRenovacoes()
        );
    }

    /**
     * Cria um registro de persistência a partir do domínio.
     *
     * O MaterialRegistro deve ser recuperado pelo repositório.
     * O ID do empréstimo será gerado pelo banco de dados.
     */
    public static EmprestimoRegistro paraRegistro(
            Emprestimo emprestimo,
            MaterialRegistro material
    ) {
        if (emprestimo == null) {
            throw new IllegalArgumentException(
                "Empréstimo não pode ser nulo."
            );
        }

        if (material == null) {
            throw new IllegalArgumentException(
                "Registro de material não pode ser nulo."
            );
        }

        if (emprestimo.getMaterial().getId() != material.getId()) {
            throw new IllegalArgumentException(
                "O registro de material não corresponde ao empréstimo."
            );
        }

        return new EmprestimoRegistro(
            emprestimo.getLeitor(),
            material,
            emprestimo.getDataEmprestimo(),
            emprestimo.getDataPrevistaDevolucao(),
            emprestimo.getDataDevolucao(),
            emprestimo.getStatus(),
            emprestimo.getQuantidadeRenovacoes()
        );
    }
}
