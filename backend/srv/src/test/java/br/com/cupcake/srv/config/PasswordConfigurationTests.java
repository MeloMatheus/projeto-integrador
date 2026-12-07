package br.com.cupcake.srv.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordConfigurationTests {
    @Test
    void configuredEncoderHashesAndVerifiesPasswords() {
        PasswordEncoder encoder = new PasswordConfiguration().passwordEncoder();

        String encoded = encoder.encode("senha-segura");

        assertNotEquals("senha-segura", encoded);
        assertTrue(encoder.matches("senha-segura", encoded));
    }
}
