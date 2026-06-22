package mx.ipn.banca.movimientos.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/api/health/movimientos")
    public Map<String, String> health() {
        return Map.of("service", "movimiento-service", "status", "UP");
    }
}
