package com.example.ms_transaction_service.service;

import com.example.ms_transaction_service.dto.CuentaRequest;
import com.example.ms_transaction_service.dto.CuentaResponse;
import com.example.ms_transaction_service.entity.Cuenta;
import java.util.List;

/**
 * Reglas de negocio de cuentas: alta, edicion, baja y consulta. La implementacion valida
 * contra ms-client-service (via gRPC) que el cliente exista y este activo antes de dejarlo
 * abrir una cuenta. Ver {@code CuentaServiceImpl}.
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
public interface CuentaService {

    List<CuentaResponse> findAllByCliente(Long clienteId);

    /**
     * Abre una cuenta nueva, validando primero que el cliente exista y este activo.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    CuentaResponse create(Long clienteId, CuentaRequest request);

    /**
     * Actualiza una cuenta solo si pertenece al cliente que la pide.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    CuentaResponse partialUpdate(Long id, Long clienteId, CuentaRequest request);

    /**
     * Baja logica de la cuenta, tambien restringida al dueno.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    void delete(Long id, Long clienteId);

    /**
     * Busca la entidad Cuenta cruda por id; la usan otros services (movimientos, reportes)
     * que necesitan el objeto persistente.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    Cuenta getCuenta(Long id);

    Cuenta getCuentaByNumero(String numeroCuenta);
}
