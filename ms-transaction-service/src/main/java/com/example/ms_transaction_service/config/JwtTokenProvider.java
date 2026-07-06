package com.example.ms_transaction_service.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Version de solo-lectura del provider de JWT: aqui no se generan tokens (eso es trabajo de
 * ms-client-service), solo se verifican con la misma clave compartida via {@code jwt.secret}.
 *
 * @author Henry Perez
 * @since 2026-07-05
 * @version 1.0
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Extrae el id del cliente del subject del token; asume que ya paso o va a pasar por
     * {@link #isTokenValid(String)}.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    public Long getClientIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.parseLong(claims.getSubject());
    }

    /**
     * Verifica firma y expiracion; cualquier error de parseo (token corrupto o firmado con
     * otra clave) se traduce en false en vez de propagar la excepcion.
     *
     * @author Henry Perez
     * @since 2026-07-05
     * @version 1.0
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getExpiration().after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }
}
