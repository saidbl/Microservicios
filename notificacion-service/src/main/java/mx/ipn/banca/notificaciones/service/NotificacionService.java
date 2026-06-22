package mx.ipn.banca.notificaciones.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import mx.ipn.banca.notificaciones.dto.CrearNotificacionRequest;
import mx.ipn.banca.notificaciones.model.Notificacion;

@Service
public class NotificacionService {

    private final List<Notificacion> notificaciones = new CopyOnWriteArrayList<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    public Notificacion crear(CrearNotificacionRequest request) {
        Notificacion notificacion = new Notificacion(
            secuencia.incrementAndGet(),
            request.cuentaId(),
            request.titular().trim(),
            request.evento().trim().toUpperCase(),
            request.mensaje().trim(),
            LocalDateTime.now()
        );
        notificaciones.add(notificacion);
        return notificacion;
    }

    public List<Notificacion> listar() {
        return notificaciones.stream()
            .sorted(Comparator.comparing(Notificacion::fecha).reversed())
            .toList();
    }

    public List<Notificacion> listarPorCuenta(Long cuentaId) {
        return notificaciones.stream()
            .filter(notificacion -> notificacion.cuentaId().equals(cuentaId))
            .sorted(Comparator.comparing(Notificacion::fecha).reversed())
            .toList();
    }
}
