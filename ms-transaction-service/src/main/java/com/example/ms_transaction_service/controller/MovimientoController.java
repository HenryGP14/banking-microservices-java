package com.example.ms_transaction_service.controller;

import com.example.ms_transaction_service.dto.BasicResponse;
import com.example.ms_transaction_service.dto.MovimientoRequest;
import com.example.ms_transaction_service.dto.MovimientoResponse;
import com.example.ms_transaction_service.dto.MovimientoReversionRequest;
import com.example.ms_transaction_service.service.MovimientoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService movimientoService;

    @GetMapping
    public BasicResponse<List<MovimientoResponse>> findByNumeroCuenta(
            Authentication authentication, @RequestParam String numeroCuenta) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(),
                "Listado de movimientos obtenido exitosamente",
                movimientoService.findByNumeroCuenta(numeroCuenta, clienteId));
    }

    @PostMapping
    public ResponseEntity<BasicResponse<MovimientoResponse>> create(
            Authentication authentication, @Valid @RequestBody MovimientoRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BasicResponse.success(
                        HttpStatus.CREATED.value(),
                        "Movimiento registrado exitosamente",
                        movimientoService.create(clienteId, request)));
    }

    @DeleteMapping("/{id}")
    public BasicResponse<Void> revertir(
            Authentication authentication, @PathVariable Long id, @Valid @RequestBody MovimientoReversionRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        movimientoService.revertir(id, clienteId, request.getMotivo());
        return BasicResponse.success(HttpStatus.OK.value(), "Movimiento revertido exitosamente");
    }
}
