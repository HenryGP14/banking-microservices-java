package com.example.ms_transaction_service.service;

import com.example.ms_transaction_service.dto.MovimientoRequest;
import com.example.ms_transaction_service.dto.MovimientoResponse;
import java.util.List;

public interface MovimientoService {

    List<MovimientoResponse> findByNumeroCuenta(String numeroCuenta, Long clienteId);

    MovimientoResponse create(Long clienteId, MovimientoRequest request);

    void revertir(Long id, Long clienteId, String motivo);
}
