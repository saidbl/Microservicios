package mx.ipn.banca.notificaciones.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/api/health/notificaciones")
    public Map<String, String> health() {
        return Map.of("service", "notificacion-service", "status", "UP");
    }
}
