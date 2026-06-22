package mx.ipn.banca.cuentas.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import mx.ipn.banca.cuentas.model.CuentaBancaria;
import mx.ipn.banca.cuentas.model.OperacionSaldo;

@Service
public class CuentaService {

    private final Map<Long, CuentaBancaria> cuentas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(1000);
    private final IntegracionService integracionService;

    public CuentaService(IntegracionService integracionService) {
        this.integracionService = integracionService;
    }

    public CuentaBancaria crearCuenta(String titular) {
        Long id = secuencia.incrementAndGet();
        CuentaBancaria cuenta = new CuentaBancaria(id, titular.trim());
        cuentas.put(id, cuenta);
        integracionService.registrarApertura(cuenta);
        return cuenta;
    }

    public List<CuentaBancaria> listarCuentas() {
        return cuentas.values().stream()
            .sorted(Comparator.comparing(CuentaBancaria::getId))
            .toList();
    }

    public CuentaBancaria buscarCuenta(Long id) {
        CuentaBancaria cuenta = cuentas.get(id);
        if (cuenta == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La cuenta no existe");
        }
        return cuenta;
    }

    public CuentaBancaria depositar(Long id, BigDecimal monto) {
        CuentaBancaria cuenta = buscarCuenta(id);
        OperacionSaldo saldos = cuenta.depositar(monto);
        integracionService.registrarDeposito(cuenta, monto, saldos);
        return cuenta;
    }

    public CuentaBancaria retirar(Long id, BigDecimal monto) {
        CuentaBancaria cuenta = buscarCuenta(id);
        try {
            OperacionSaldo saldos = cuenta.retirar(monto);
            integracionService.registrarRetiro(cuenta, monto, saldos);
            return cuenta;
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }
}
