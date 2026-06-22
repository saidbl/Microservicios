package mx.ipn.banca.cuentas.controller;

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
import mx.ipn.banca.cuentas.dto.CrearCuentaRequest;
import mx.ipn.banca.cuentas.dto.MontoRequest;
import mx.ipn.banca.cuentas.model.CuentaBancaria;
import mx.ipn.banca.cuentas.service.CuentaService;

@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CuentaBancaria crearCuenta(@Valid @RequestBody CrearCuentaRequest request) {
        return cuentaService.crearCuenta(request.titular());
    }

    @GetMapping
    public List<CuentaBancaria> listarCuentas() {
        return cuentaService.listarCuentas();
    }

    @GetMapping("/{id}")
    public CuentaBancaria consultarCuenta(@PathVariable Long id) {
        return cuentaService.buscarCuenta(id);
    }

    @PostMapping("/{id}/depositos")
    public CuentaBancaria depositar(
        @PathVariable Long id,
        @Valid @RequestBody MontoRequest request
    ) {
        return cuentaService.depositar(id, request.monto());
    }

    @PostMapping("/{id}/retiros")
    public CuentaBancaria retirar(
        @PathVariable Long id,
        @Valid @RequestBody MontoRequest request
    ) {
        return cuentaService.retirar(id, request.monto());
    }
}
