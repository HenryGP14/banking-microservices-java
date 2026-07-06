package com.example.ms_transaction_service.grpc;

/**
 * Sobre interno (independiente de protobuf) que agrupa la operacion pedida y su payload ya
 * como objeto Java, para que {@code GrpcClientNative} y {@code GrpcWireAdapter} no necesiten
 * conocer tipos de io.grpc.
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
public record GrpcMessage<T>(ClientGrpcOperation operation, T body) {

    public static <T> GrpcMessage<T> of(ClientGrpcOperation operation, T body) {
        return new GrpcMessage<>(operation, body);
    }
}
