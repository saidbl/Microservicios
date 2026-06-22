# Práctica 8 — Banco IPN con microservicios

Evolución de la aplicación web/PWA bancaria hacia una arquitectura de microservicios.

## Componentes

| Componente | Puerto | Responsabilidad |
|---|---:|---|
| `api-gateway` | 8081 | Entrada única, enrutamiento y PWA |
| `cuenta-service` | 8082 | Cuentas, depósitos y retiros |
| `movimiento-service` | 8083 | Historial independiente de movimientos |
| `notificacion-service` | 8084 | Notificaciones y comprobantes |

## Flujo de una operación

1. La PWA envía una petición al API Gateway.
2. El Gateway la dirige a `cuenta-service`.
3. `cuenta-service` actualiza el saldo.
4. `cuenta-service` registra el evento en `movimiento-service`.
5. `cuenta-service` genera un comprobante en `notificacion-service`.
6. La respuesta regresa a la PWA a través del Gateway.

## Ejecución

Consulta `LEEME_PRACTICA_8.txt` para ejecución manual, Docker y pruebas.
