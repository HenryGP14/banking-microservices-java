package com.example.ms_client_service.service;

import com.example.ms_client_service.dto.ClienteRequest;
import com.example.ms_client_service.dto.ClienteResponse;
import com.example.ms_client_service.dto.LoginRequest;
import com.example.ms_client_service.dto.LoginResponse;
import com.example.ms_client_service.entity.Cliente;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * Reglas de negocio de cliente: alta, edicion, baja logica y autenticacion. La implementacion
 * real esta en {@link com.example.ms_client_service.service.impl.ClienteServiceImpl}.
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
public interface ClienteService {

    List<ClienteResponse> findAll();

    ClienteResponse findById(Long id);

    ClienteResponse create(ClienteRequest request);

    ClienteResponse update(Long id, ClienteRequest request);

    /**
     * Actualiza solo los campos que vienen informados en el request; el resto se conserva.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    ClienteResponse partialUpdate(Long id, ClienteRequest request);

    /**
     * Baja logica: no borra el registro, solo lo marca inactivo.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    void delete(Long id);

    /**
     * Valida credenciales y, si son correctas, emite un JWT y persiste la sesion.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    LoginResponse login(LoginRequest request, HttpServletRequest httpRequest);

    /**
     * Busca la entidad Cliente cruda (no el DTO); la usan otros services internos que
     * necesitan el objeto persistente, no la respuesta publica.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    Cliente getCliente(Long id);
}
