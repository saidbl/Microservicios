package mx.ipn.banca.cuentas.dto;

import java.math.BigDecimal;

public record RegistrarMovimientoRequest(
    Long cuentaId,
    String titular,
    String tipo,
    BigDecimal monto,
    BigDecimal saldoAnterior,
    BigDecimal saldoNuevo
) {
}
