package mx.ipn.banca.gateway.controller;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@RestController
public class GatewayController {

    private final WebClient webClient;
    private final String cuentasUrl;
    private final String movimientosUrl;
    private final String notificacionesUrl;

    public GatewayController(
        WebClient.Builder builder,
        @Value("${services.cuentas.url}") String cuentasUrl,
        @Value("${services.movimientos.url}") String movimientosUrl,
        @Value("${services.notificaciones.url}") String notificacionesUrl
    ) {
        this.webClient = builder.build();
        this.cuentasUrl = cuentasUrl;
        this.movimientosUrl = movimientosUrl;
        this.notificacionesUrl = notificacionesUrl;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of(
            "application", "api-gateway",
            "status", "UP",
            "message", "El gateway del Banco IPN está funcionando"
        );
    }

    @GetMapping("/api/estado-servicios")
    public Mono<Map<String, Object>> estadoServicios() {
        Mono<Map<String, String>> cuentas = comprobar(
            "cuenta-service", cuentasUrl + "/api/health/cuentas");
        Mono<Map<String, String>> movimientos = comprobar(
            "movimiento-service", movimientosUrl + "/api/health/movimientos");
        Mono<Map<String, String>> notificaciones = comprobar(
            "notificacion-service", notificacionesUrl + "/api/health/notificaciones");

        return Mono.zip(cuentas, movimientos, notificaciones)
            .map(resultado -> {
                Map<String, Object> respuesta = new LinkedHashMap<>();
                respuesta.put("gateway", Map.of("service", "api-gateway", "status", "UP"));
                respuesta.put("cuentas", resultado.getT1());
                respuesta.put("movimientos", resultado.getT2());
                respuesta.put("notificaciones", resultado.getT3());
                return respuesta;
            });
    }

    private Mono<Map<String, String>> comprobar(String nombre, String url) {
        return webClient.get()
            .uri(url)
            .retrieve()
            .bodyToMono(new org.springframework.core.ParameterizedTypeReference<Map<String, String>>() {})
            .timeout(Duration.ofSeconds(2))
            .onErrorReturn(Map.of("service", nombre, "status", "DOWN"));
    }
}
