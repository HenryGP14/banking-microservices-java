package com.example.ms_transaction_service.grpc.wire;

import com.example.ms_transaction_service.grpc.ClientGrpcOperation;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Fachada publica sin tipos de cable gRPC. Solo objetos Java.
 */
@Component
@RequiredArgsConstructor
public class ClientGrpcClientEndpoint {

    private final GrpcClientNative grpcClient;

    public <T> CompletableFuture<T> sendAsync(ClientGrpcOperation operation, Object requestBody) {
        return grpcClient.send(operation, requestBody);
    }
}
