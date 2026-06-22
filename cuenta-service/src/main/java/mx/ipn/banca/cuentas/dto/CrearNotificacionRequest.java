package mx.ipn.banca.cuentas.dto;

public record CrearNotificacionRequest(
    Long cuentaId,
    String titular,
    String evento,
    String mensaje
) {
}
