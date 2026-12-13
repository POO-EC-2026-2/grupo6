
package persistence;

import model.ItemAcervo;
import model.Reserva;

/**
 * Converte registros de reserva entre persistência e domínio.
 */
public final class ReservaMapper {

    private ReservaMapper() {
    }

    /**
     * Reconstrói uma reserva de domínio.
     *
     * O material deve ser previamente reconstruído pelo MaterialMapper.
     */
    public static Reserva paraDominio(
            ReservaRegistro registro,
            ItemAcervo material
    ) {
        if (registro == null) {
            throw new IllegalArgumentException(
                "Registro de reserva não pode ser nulo."
            );
        }

        if (material == null) {
            throw new IllegalArgumentException(
                "Material da reserva não pode ser nulo."
            );
        }

        if (registro.getId() <= 0) {
            throw new IllegalStateException(
                "ID da reserva persistida é inválido."
            );
        }

        if (registro.getMaterial() == null
                || registro.getMaterial().getId() != material.getId()) {
            throw new IllegalStateException(
                "O material informado não corresponde à reserva."
            );
        }

        return new Reserva(
            registro.getId(),
            registro.getLeitor(),
            material,
            registro.getDataSolicitacao(),
            registro.getStatus()
        );
    }

    /**
     * Cria um registro de persistência a partir do domínio.
     *
     * O MaterialRegistro deve ser recuperado pelo repositório.
     * O ID da reserva será gerado pelo banco de dados.
     */
    public static ReservaRegistro paraRegistro(
            Reserva reserva,
            MaterialRegistro material
    ) {
        if (reserva == null) {
            throw new IllegalArgumentException(
                "Reserva não pode ser nula."
            );
        }

        if (material == null) {
            throw new IllegalArgumentException(
                "Registro de material não pode ser nulo."
            );
        }

        if (reserva.getMaterial().getId() != material.getId()) {
            throw new IllegalArgumentException(
                "O registro de material não corresponde à reserva."
            );
        }

        return new ReservaRegistro(
            reserva.getLeitor(),
            material,
            reserva.getDataSolicitacao(),
            reserva.getStatus()
        );
    }
}
