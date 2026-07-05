package com.example.ms_transaction_service.grpc;

public record GrpcMessage<T>(ClientGrpcOperation operation, T body) {

    public static <T> GrpcMessage<T> of(ClientGrpcOperation operation, T body) {
        return new GrpcMessage<>(operation, body);
    }
}
