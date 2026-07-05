package com.example.ms_client_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CryptoConfig {

    public CryptoConfig(@Value("${crypto.aes.secret}") String secret) {
        AesAttributeConverter.init(secret);
    }
}
