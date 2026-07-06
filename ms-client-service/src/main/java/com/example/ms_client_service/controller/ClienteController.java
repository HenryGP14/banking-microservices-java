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

/**
 * Expone el CRUD de clientes y el login. Los endpoints "/me" no reciben id por parametro:
 * lo toman del principal que dejo {@link com.example.ms_client_service.config.JwtAuthenticationFilter},
 * asi un cliente autenticado solo puede leer/tocar su propio registro.
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    /**
     * Lista todos los clientes; es publico, sin filtrar por el usuario autenticado.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @GetMapping("/clientes")
    public BasicResponse<List<ClienteResponse>> findAll() {
        return BasicResponse.success(
                HttpStatus.OK.value(), "Listado de clientes obtenido exitosamente", clienteService.findAll());
    }

    /**
     * Devuelve el cliente asociado al token de la peticion (nunca el de otro id).
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @GetMapping("/clientes/me")
    public BasicResponse<ClienteResponse> findAuthenticated(Authentication authentication) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(), "Cliente obtenido exitosamente", clienteService.findById(clienteId));
    }

    /**
     * Alta de cliente nuevo; es el unico POST de este recurso que no exige token, porque
     * todavia no existe sesion en ese punto.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @PostMapping("/clientes")
    public ResponseEntity<BasicResponse<ClienteResponse>> create(@Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BasicResponse.success(
                        HttpStatus.CREATED.value(), "Cliente registrado exitosamente", clienteService.create(request)));
    }

    /**
     * Reemplaza todos los datos editables del cliente autenticado.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @PutMapping("/clientes/me")
    public BasicResponse<ClienteResponse> update(Authentication authentication, @Valid @RequestBody ClienteRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(), "Cliente actualizado exitosamente", clienteService.update(clienteId, request));
    }

    /**
     * Igual que update, pero acepta el body incompleto: solo pisa los campos que vienen
     * informados (ver logica de merge en {@link ClienteService#partialUpdate}).
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @PatchMapping("/clientes/me")
    public BasicResponse<ClienteResponse> partialUpdate(Authentication authentication, @RequestBody ClienteRequest request) {
        Long clienteId = (Long) authentication.getPrincipal();
        return BasicResponse.success(
                HttpStatus.OK.value(), "Cliente actualizado exitosamente", clienteService.partialUpdate(clienteId, request));
    }

    /**
     * Da de baja al cliente autenticado (baja logica, ver {@link ClienteService#delete}).
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @DeleteMapping("/clientes/me")
    public BasicResponse<Void> delete(Authentication authentication) {
        Long clienteId = (Long) authentication.getPrincipal();
        clienteService.delete(clienteId);
        return BasicResponse.success(HttpStatus.OK.value(), "Cliente eliminado exitosamente");
    }

    /**
     * Valida credenciales y emite el JWT de sesion; recibe el {@code HttpServletRequest} para
     * que el service pueda registrar IP/user-agent en la auditoria del login.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    @PostMapping("/auth/login")
    public BasicResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return BasicResponse.success(
                HttpStatus.OK.value(), "Inicio de sesion exitoso", clienteService.login(request, httpRequest));
    }
}
