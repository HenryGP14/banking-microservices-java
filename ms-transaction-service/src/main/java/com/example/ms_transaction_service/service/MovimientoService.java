package com.example.ms_transaction_service.service;

import com.example.ms_transaction_service.dto.MovimientoRequest;
import com.example.ms_transaction_service.dto.MovimientoResponse;
import java.util.List;

/**
 * Reglas de negocio de depositos, retiros y reversiones. Controla el saldo disponible antes
 * de descontar un retiro y que cada operacion pertenezca al cliente autenticado.
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
public interface MovimientoService {

    List<MovimientoResponse> findByNumeroCuenta(String numeroCuenta, Long clienteId);

    /**
     * Aplica un deposito o un retiro; un retiro que deje saldo negativo se rechaza antes de
     * tocar la base de datos.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    MovimientoResponse create(Long clienteId, MovimientoRequest request);

    /**
     * Anula el movimiento devolviendo su efecto sobre el saldo de la cuenta.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    void revertir(Long id, Long clienteId, String motivo);
}
