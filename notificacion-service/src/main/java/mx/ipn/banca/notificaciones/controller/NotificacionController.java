package mx.ipn.banca.notificaciones.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import mx.ipn.banca.notificaciones.dto.CrearNotificacionRequest;
import mx.ipn.banca.notificaciones.model.Notificacion;
import mx.ipn.banca.notificaciones.service.NotificacionService;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notificacion crear(@Valid @RequestBody CrearNotificacionRequest request) {
        return notificacionService.crear(request);
    }

    @GetMapping
    public List<Notificacion> listar() {
        return notificacionService.listar();
    }

    @GetMapping("/cuenta/{cuentaId}")
    public List<Notificacion> listarPorCuenta(@PathVariable Long cuentaId) {
        return notificacionService.listarPorCuenta(cuentaId);
    }
}
