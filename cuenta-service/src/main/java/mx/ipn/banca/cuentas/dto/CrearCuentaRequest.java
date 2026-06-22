package mx.ipn.banca.cuentas.dto;

import jakarta.validation.constraints.NotBlank;

public record CrearCuentaRequest(
    @NotBlank(message = "El nombre del titular es obligatorio")
    String titular
) {
}
