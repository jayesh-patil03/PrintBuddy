package com.printbuddy.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Registers the password encoder as a Spring-managed bean.
 * This uses spring-security-crypto only, without enabling web security yet.
 */
@Configuration
public class PasswordConfig
{

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        // The service will receive this bean through constructor injection.
        return new BCryptPasswordEncoder();
    }
}