package com.example.ms_client_service.service;

import com.example.ms_client_service.dto.ClienteRequest;
import com.example.ms_client_service.dto.ClienteResponse;
import com.example.ms_client_service.dto.LoginRequest;
import com.example.ms_client_service.dto.LoginResponse;
import com.example.ms_client_service.entity.Cliente;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

public interface ClienteService {

    List<ClienteResponse> findAll();

    ClienteResponse findById(Long id);

    ClienteResponse create(ClienteRequest request);

    ClienteResponse update(Long id, ClienteRequest request);

    ClienteResponse partialUpdate(Long id, ClienteRequest request);

    void delete(Long id);

    LoginResponse login(LoginRequest request, HttpServletRequest httpRequest);

    Cliente getCliente(Long id);
}
