package mx.ipn.banca.movimientos.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Movimiento(
    Long id,
    Long cuentaId,
    String titular,
    String tipo,
    BigDecimal monto,
    BigDecimal saldoAnterior,
    BigDecimal saldoNuevo,
    LocalDateTime fecha
) {
}
