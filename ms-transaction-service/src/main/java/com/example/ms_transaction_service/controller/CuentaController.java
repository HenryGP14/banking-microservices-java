package com.example.ms_transaction_service.controller;

import com.example.ms_transaction_service.dto.BasicResponse;
import com.example.ms_transaction_service.dto.CuentaRequest;
import com.example.ms_transaction_service.dto.CuentaResponse;
import com.example.ms_transaction_service.service.CuentaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @GetMapping
    public BasicResponse<List<CuentaResponse>> findAll(Authentication authentication) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(),
                "Listado de cuentas obtenido exitosamente",
                cuentaService.findAllByCliente(clienteId));
    }

    @PostMapping
    public ResponseEntity<BasicResponse<CuentaResponse>> create(
            Authentication authentication, @Valid @RequestBody CuentaRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BasicResponse.success(
                        HttpStatus.CREATED.value(),
                        "Cuenta registrada exitosamente",
                        cuentaService.create(clienteId, request)));
    }

    @PatchMapping("/{id}")
    public BasicResponse<CuentaResponse> partialUpdate(
            Authentication authentication, @PathVariable Long id, @RequestBody CuentaRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(),
                "Cuenta actualizada exitosamente",
                cuentaService.partialUpdate(id, clienteId, request));
    }

    @DeleteMapping("/{id}")
    public BasicResponse<Void> delete(Authentication authentication, @PathVariable Long id) {
        Long clienteId = (Long) authentication.getPrincipal();
        cuentaService.delete(id, clienteId);
        return BasicResponse.success(HttpStatus.OK.value(), "Cuenta eliminada exitosamente");
    }
}
