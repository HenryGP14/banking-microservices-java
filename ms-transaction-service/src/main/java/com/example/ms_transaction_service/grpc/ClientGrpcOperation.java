package com.example.ms_transaction_service.grpc;

/**
 * Operaciones gRPC que este microservicio puede pedirle a ms-client-service para
 * consultar o validar clientes antes de operar cuentas y movimientos.
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
public enum ClientGrpcOperation {
    GET_CLIENT_BY_ID,
    GET_CLIENT_BY_IDENTIFICACION,
    VALIDATE_CLIENT
}
