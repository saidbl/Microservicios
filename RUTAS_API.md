# Rutas de la arquitectura

Todas las rutas públicas se consumen por el API Gateway en `http://localhost:8081`.

## Gateway

- `GET /api/health`
- `GET /api/estado-servicios`

## Cuenta Service

- `POST /api/cuentas`
- `GET /api/cuentas`
- `GET /api/cuentas/{id}`
- `POST /api/cuentas/{id}/depositos`
- `POST /api/cuentas/{id}/retiros`

## Movimiento Service

- `POST /api/movimientos`
- `GET /api/movimientos`
- `GET /api/movimientos/cuenta/{cuentaId}`

## Notificación Service

- `POST /api/notificaciones`
- `GET /api/notificaciones`
- `GET /api/notificaciones/cuenta/{cuentaId}`
