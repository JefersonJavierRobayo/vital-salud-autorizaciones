package com.vitalsalud.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vitalsalud.dto.AutorizacionResponse;
import com.vitalsalud.dto.CrearAutorizacionRequest;
import com.vitalsalud.service.AutorizacionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1")
public class AutorizacionController {

    private final AutorizacionService service;

    public AutorizacionController(AutorizacionService service) {
        this.service = service;
    }

    @PostMapping("/autorizaciones")
    public ResponseEntity<AutorizacionResponse> crear(
            @RequestHeader("Idempotency-Key") String key,
            @Valid @RequestBody CrearAutorizacionRequest request,
            Authentication auth) {

        var autorizacion = service.crear(request, key);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(AutorizacionResponse.from(autorizacion, esClinica(auth)));
    }

    @GetMapping("/autorizaciones/{id}")
    public AutorizacionResponse obtener(
            @PathVariable Long id,
            Authentication auth) {

        return AutorizacionResponse.from(service.obtener(id), esClinica(auth));
    }

    @GetMapping("/afiliados/{idAfiliado}/autorizaciones")
    public Page<AutorizacionResponse> historial(
            @PathVariable String idAfiliado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano,
            Authentication auth) {

        return service.historial(idAfiliado, pagina, tamano)
                .map(a -> AutorizacionResponse.from(a, esClinica(auth)));
    }

    private boolean esClinica(Authentication auth) {
        return auth != null
                && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CLINICA".equals(a.getAuthority()));
    }
}