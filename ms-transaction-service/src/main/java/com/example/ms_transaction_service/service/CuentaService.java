package com.example.ms_transaction_service.service;

import com.example.ms_transaction_service.dto.CuentaRequest;
import com.example.ms_transaction_service.dto.CuentaResponse;
import com.example.ms_transaction_service.entity.Cuenta;
import java.util.List;

public interface CuentaService {

    List<CuentaResponse> findAllByCliente(Long clienteId);

    CuentaResponse create(Long clienteId, CuentaRequest request);

    CuentaResponse partialUpdate(Long id, Long clienteId, CuentaRequest request);

    void delete(Long id, Long clienteId);

    Cuenta getCuenta(Long id);

    Cuenta getCuentaByNumero(String numeroCuenta);
}
