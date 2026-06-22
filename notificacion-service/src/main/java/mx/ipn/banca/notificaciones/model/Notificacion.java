package mx.ipn.banca.notificaciones.model;

import java.time.LocalDateTime;

public record Notificacion(
    Long id,
    Long cuentaId,
    String titular,
    String evento,
    String mensaje,
    LocalDateTime fecha
) {
}
