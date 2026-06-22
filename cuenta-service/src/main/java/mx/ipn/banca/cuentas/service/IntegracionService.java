package mx.ipn.banca.cuentas.service;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import mx.ipn.banca.cuentas.dto.CrearNotificacionRequest;
import mx.ipn.banca.cuentas.dto.RegistrarMovimientoRequest;
import mx.ipn.banca.cuentas.model.CuentaBancaria;
import mx.ipn.banca.cuentas.model.OperacionSaldo;

@Service
public class IntegracionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(IntegracionService.class);

    private final RestClient movimientosClient;
    private final RestClient notificacionesClient;

    public IntegracionService(
        @Value("${services.movimientos.url}") String movimientosUrl,
        @Value("${services.notificaciones.url}") String notificacionesUrl
    ) {
        this.movimientosClient = RestClient.builder().baseUrl(movimientosUrl).build();
        this.notificacionesClient = RestClient.builder().baseUrl(notificacionesUrl).build();
    }

    public void registrarApertura(CuentaBancaria cuenta) {
        registrarMovimiento(cuenta, "APERTURA", BigDecimal.ZERO,
            new OperacionSaldo(BigDecimal.ZERO, BigDecimal.ZERO));
        crearNotificacion(cuenta, "APERTURA",
            "La cuenta " + cuenta.getId() + " fue creada correctamente.");
    }

    public void registrarDeposito(CuentaBancaria cuenta, BigDecimal monto, OperacionSaldo saldos) {
        registrarMovimiento(cuenta, "DEPOSITO", monto, saldos);
        crearNotificacion(cuenta, "DEPOSITO",
            "Se depositaron $" + monto + ". Nuevo saldo: $" + saldos.saldoNuevo() + ".");
    }

    public void registrarRetiro(CuentaBancaria cuenta, BigDecimal monto, OperacionSaldo saldos) {
        registrarMovimiento(cuenta, "RETIRO", monto, saldos);
        crearNotificacion(cuenta, "RETIRO",
            "Se retiraron $" + monto + ". Nuevo saldo: $" + saldos.saldoNuevo() + ".");
    }

    private void registrarMovimiento(
        CuentaBancaria cuenta,
        String tipo,
        BigDecimal monto,
        OperacionSaldo saldos
    ) {
        try {
            movimientosClient.post()
                .uri("/api/movimientos")
                .body(new RegistrarMovimientoRequest(
                    cuenta.getId(), cuenta.getTitular(), tipo, monto,
                    saldos.saldoAnterior(), saldos.saldoNuevo()
                ))
                .retrieve()
                .toBodilessEntity();
        } catch (Exception exception) {
            LOGGER.warn("No fue posible registrar el movimiento en movimiento-service: {}",
                exception.getMessage());
        }
    }

    private void crearNotificacion(CuentaBancaria cuenta, String evento, String mensaje) {
        try {
            notificacionesClient.post()
                .uri("/api/notificaciones")
                .body(new CrearNotificacionRequest(
                    cuenta.getId(), cuenta.getTitular(), evento, mensaje
                ))
                .retrieve()
                .toBodilessEntity();
        } catch (Exception exception) {
            LOGGER.warn("No fue posible crear la notificación en notificacion-service: {}",
                exception.getMessage());
        }
    }
}
