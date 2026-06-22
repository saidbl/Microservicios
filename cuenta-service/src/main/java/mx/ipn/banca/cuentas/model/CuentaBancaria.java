package mx.ipn.banca.cuentas.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CuentaBancaria {

    private final Long id;
    private final String titular;
    private BigDecimal saldo;
    private final LocalDateTime fechaCreacion;

    public CuentaBancaria(Long id, String titular) {
        this.id = id;
        this.titular = titular;
        this.saldo = BigDecimal.ZERO;
        this.fechaCreacion = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitular() {
        return titular;
    }

    public synchronized BigDecimal getSaldo() {
        return saldo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public synchronized OperacionSaldo depositar(BigDecimal monto) {
        BigDecimal anterior = saldo;
        saldo = saldo.add(monto);
        return new OperacionSaldo(anterior, saldo);
    }

    public synchronized OperacionSaldo retirar(BigDecimal monto) {
        if (saldo.compareTo(monto) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }
        BigDecimal anterior = saldo;
        saldo = saldo.subtract(monto);
        return new OperacionSaldo(anterior, saldo);
    }
}
