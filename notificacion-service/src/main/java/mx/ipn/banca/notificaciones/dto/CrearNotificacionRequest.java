package mx.ipn.banca.notificaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearNotificacionRequest(
    @NotNull Long cuentaId,
    @NotBlank String titular,
    @NotBlank String evento,
    @NotBlank String mensaje
) {
}
