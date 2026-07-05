package com.example.ms_client_service.service;

import com.example.ms_client_service.grpc.GrpcMessage;

public interface GrpcOperationHandler {

    Object handle(GrpcMessage<?> message);
}
