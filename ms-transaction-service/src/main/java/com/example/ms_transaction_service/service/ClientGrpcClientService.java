package com.example.ms_transaction_service.service;

import com.example.ms_transaction_service.grpc.dto.ClientDto;

public interface ClientGrpcClientService {

    ClientDto getClientById(Long clientId);

    ClientDto getClientByIdentificacion(String identificacion);

    void validateClientOrThrow(Long clientId);
}
