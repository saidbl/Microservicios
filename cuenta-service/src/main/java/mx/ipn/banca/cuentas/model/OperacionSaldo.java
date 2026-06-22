package mx.ipn.banca.cuentas.model;

import java.math.BigDecimal;

public record OperacionSaldo(BigDecimal saldoAnterior, BigDecimal saldoNuevo) {
}
