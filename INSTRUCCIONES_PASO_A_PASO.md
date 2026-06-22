# Ejecución paso a paso en Windows

## Opción A: ejecución manual

Abre la carpeta principal en Visual Studio Code. Después abre cuatro terminales.

### Terminal 1 — movimientos

```powershell
cd movimiento-service
.\mvnw.cmd spring-boot:run
```

Espera el mensaje que indique que inició en el puerto `8083`.

### Terminal 2 — notificaciones

```powershell
cd notificacion-service
.\mvnw.cmd spring-boot:run
```

Espera el inicio en el puerto `8084`.

### Terminal 3 — cuentas

```powershell
cd cuenta-service
.\mvnw.cmd spring-boot:run
```

Espera el inicio en el puerto `8082`.

### Terminal 4 — API Gateway y PWA

```powershell
cd api-gateway
.\mvnw.cmd spring-boot:run
```

Abre `http://localhost:8081`.

## Orden recomendado

1. `movimiento-service`
2. `notificacion-service`
3. `cuenta-service`
4. `api-gateway`

## Prueba automática

Desde una quinta terminal, ubicada en la carpeta principal:

```powershell
.\probar-microservicios.ps1
```

## Endpoints directos

| Componente | Endpoint |
|---|---|
| Gateway | `GET http://localhost:8081/api/health` |
| Estado general | `GET http://localhost:8081/api/estado-servicios` |
| Cuentas | `GET http://localhost:8081/api/cuentas` |
| Movimientos | `GET http://localhost:8081/api/movimientos` |
| Notificaciones | `GET http://localhost:8081/api/notificaciones` |

## Evidencias recomendadas para el reporte

1. Las cuatro terminales mostrando los servicios activos.
2. La interfaz con los tres indicadores verdes.
3. La creación de una cuenta.
4. Un depósito y un retiro.
5. La tabla de movimientos.
6. Las notificaciones generadas.
7. La respuesta de `/api/estado-servicios`.
8. La prueba de apagar un microservicio y observar el indicador rojo.
