package mx.ipn.banca.movimientos.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import mx.ipn.banca.movimientos.dto.RegistrarMovimientoRequest;
import mx.ipn.banca.movimientos.model.Movimiento;

@Service
public class MovimientoService {

    private final List<Movimiento> movimientos = new CopyOnWriteArrayList<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    public Movimiento registrar(RegistrarMovimientoRequest request) {
        Movimiento movimiento = new Movimiento(
            secuencia.incrementAndGet(),
            request.cuentaId(),
            request.titular().trim(),
            request.tipo().trim().toUpperCase(),
            request.monto(),
            request.saldoAnterior(),
            request.saldoNuevo(),
            LocalDateTime.now()
        );
        movimientos.add(movimiento);
        return movimiento;
    }

    public List<Movimiento> listar() {
        return movimientos.stream()
            .sorted(Comparator.comparing(Movimiento::fecha).reversed())
            .toList();
    }

    public List<Movimiento> listarPorCuenta(Long cuentaId) {
        return movimientos.stream()
            .filter(movimiento -> movimiento.cuentaId().equals(cuentaId))
            .sorted(Comparator.comparing(Movimiento::fecha).reversed())
            .toList();
    }
}
