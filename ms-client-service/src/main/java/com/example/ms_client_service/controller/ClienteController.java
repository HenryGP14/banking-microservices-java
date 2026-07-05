package com.example.ms_client_service.controller;

import com.example.ms_client_service.dto.BasicResponse;
import com.example.ms_client_service.dto.ClienteRequest;
import com.example.ms_client_service.dto.ClienteResponse;
import com.example.ms_client_service.dto.LoginRequest;
import com.example.ms_client_service.dto.LoginResponse;
import com.example.ms_client_service.service.ClienteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping("/clientes")
    public BasicResponse<List<ClienteResponse>> findAll() {
        return BasicResponse.success(
                HttpStatus.OK.value(), "Listado de clientes obtenido exitosamente", clienteService.findAll());
    }

    @GetMapping("/clientes/me")
    public BasicResponse<ClienteResponse> findAuthenticated(Authentication authentication) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(), "Cliente obtenido exitosamente", clienteService.findById(clienteId));
    }

    @PostMapping("/clientes")
    public ResponseEntity<BasicResponse<ClienteResponse>> create(@Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BasicResponse.success(
                        HttpStatus.CREATED.value(), "Cliente registrado exitosamente", clienteService.create(request)));
    }

    @PutMapping("/clientes/me")
    public BasicResponse<ClienteResponse> update(Authentication authentication, @Valid @RequestBody ClienteRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(), "Cliente actualizado exitosamente", clienteService.update(clienteId, request));
    }

    @PatchMapping("/clientes/me")
    public BasicResponse<ClienteResponse> partialUpdate(Authentication authentication, @RequestBody ClienteRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(), "Cliente actualizado exitosamente", clienteService.partialUpdate(clienteId, request));
    }

    @DeleteMapping("/clientes/me")
    public BasicResponse<Void> delete(Authentication authentication) {
        Long clienteId = (Long) authentication.getPrincipal();
        clienteService.delete(clienteId);
        return BasicResponse.success(HttpStatus.OK.value(), "Cliente eliminado exitosamente");
    }

    @PostMapping("/auth/login")
    public BasicResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return BasicResponse.success(
                HttpStatus.OK.value(), "Inicio de sesion exitoso", clienteService.login(request, httpRequest));
    }
}
