package mx.ipn.banca.movimientos.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrarMovimientoRequest(
    @NotNull Long cuentaId,
    @NotBlank String titular,
    @NotBlank String tipo,
    @NotNull BigDecimal monto,
    @NotNull BigDecimal saldoAnterior,
    @NotNull BigDecimal saldoNuevo
) {
}
