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

/**
 * Deposito, retiro, consulta y reversion de movimientos. Todas las operaciones se validan
 * contra el cliente autenticado, nunca contra el numero de cuenta a secas.
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService movimientoService;

    /**
     * Lista el historial de una cuenta puntual; el service se encarga de rechazar la
     * consulta si la cuenta no es del cliente autenticado.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @GetMapping
    public BasicResponse<List<MovimientoResponse>> findByNumeroCuenta(
            Authentication authentication, @RequestParam String numeroCuenta) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(),
                "Listado de movimientos obtenido exitosamente",
                movimientoService.findByNumeroCuenta(numeroCuenta, clienteId));
    }

    /**
     * Registra un deposito o retiro; el service valida saldo disponible antes de aplicar
     * un retiro (ver {@code SaldoNoDisponibleException}).
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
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

    /**
     * Anula un movimiento existente devolviendo el saldo afectado, dejando registrado el
     * motivo de la reversion.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @DeleteMapping("/{id}")
    public BasicResponse<Void> revertir(
            Authentication authentication, @PathVariable Long id, @Valid @RequestBody MovimientoReversionRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        movimientoService.revertir(id, clienteId, request.getMotivo());
        return BasicResponse.success(HttpStatus.OK.value(), "Movimiento revertido exitosamente");
    }
}
