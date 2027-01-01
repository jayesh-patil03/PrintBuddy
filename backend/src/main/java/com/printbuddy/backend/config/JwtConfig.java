package com.printbuddy.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class JwtConfig
{

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String encodedSecret)
    {

        // The secret must come from an environment variable, never Git.
        byte[] keyBytes = Base64.getDecoder().decode(encodedSecret);

        // HS256 requires at least 256 bits (32 bytes) of secret key material.
        if (keyBytes.length < 32)
        {
            throw new IllegalStateException(
                    "JWT_SECRET must contain at least 32 Base64-decoded bytes");
        }

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey)
    {
        // The encoder creates and signs tokens with the server's secret key.
        return NimbusJwtEncoder.withSecretKey(jwtSecretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey,
                                 @Value("${app.jwt.issuer}") String issuer)
    {
        // Accept only HS256 tokens signed with the correct secret.
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        // Validate standard timestamps (including expiry) and the expected issuer.
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));

        return decoder;
    }
}

