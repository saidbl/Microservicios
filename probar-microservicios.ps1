$base = "http://localhost:8081"

Write-Host "1. Comprobando gateway..." -ForegroundColor Cyan
Invoke-RestMethod -Uri "$base/api/health"

Write-Host "`n2. Estado de microservicios..." -ForegroundColor Cyan
Invoke-RestMethod -Uri "$base/api/estado-servicios" | ConvertTo-Json -Depth 5

Write-Host "`n3. Creando cuenta..." -ForegroundColor Cyan
$cuenta = Invoke-RestMethod `
  -Method Post `
  -Uri "$base/api/cuentas" `
  -ContentType "application/json" `
  -Body '{"titular":"Ximena"}'
$cuenta | Format-Table

$id = $cuenta.id

Write-Host "`n4. Depositando 500..." -ForegroundColor Cyan
Invoke-RestMethod `
  -Method Post `
  -Uri "$base/api/cuentas/$id/depositos" `
  -ContentType "application/json" `
  -Body '{"monto":500}' | Format-Table

Write-Host "`n5. Retirando 200..." -ForegroundColor Cyan
Invoke-RestMethod `
  -Method Post `
  -Uri "$base/api/cuentas/$id/retiros" `
  -ContentType "application/json" `
  -Body '{"monto":200}' | Format-Table

Write-Host "`n6. Historial generado por movimiento-service..." -ForegroundColor Cyan
Invoke-RestMethod -Uri "$base/api/movimientos/cuenta/$id" | Format-Table

Write-Host "`n7. Notificaciones generadas por notificacion-service..." -ForegroundColor Cyan
Invoke-RestMethod -Uri "$base/api/notificaciones/cuenta/$id" | Format-Table
