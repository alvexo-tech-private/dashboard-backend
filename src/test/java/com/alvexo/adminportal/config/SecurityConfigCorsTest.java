package com.alvexo.adminportal.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityConfigCorsTest {

    @Test
    void addsHttpsFormOfNonLocalHttpOrigins() {
        assertEquals(
                List.of("http://localhost:4200", "http://dev-api.alvexotech.com", "https://dev-api.alvexotech.com"),
                SecurityConfig.withHttpsVariants(List.of("http://localhost:4200", " http://dev-api.alvexotech.com ")));
    }

    @Test
    void keepsHttpsOriginsAndSkipsBlanksAndDuplicates() {
        assertEquals(
                List.of("https://dev-api.alvexotech.com", "http://127.0.0.1:4200"),
                SecurityConfig.withHttpsVariants(List.of("https://dev-api.alvexotech.com", "", "http://127.0.0.1:4200",
                        "https://dev-api.alvexotech.com")));
    }

    @Test
    void sameHostOriginIsRecognisedWhateverTheScheme() {
        assertTrue(SecurityConfig.isSameHost("https://dev-api.alvexotech.com", "dev-api.alvexotech.com"));
        assertTrue(SecurityConfig.isSameHost("http://dev-api.alvexotech.com", "dev-api.alvexotech.com"));
        assertTrue(SecurityConfig.isSameHost("http://localhost:4200", "localhost:4200"));
        assertFalse(SecurityConfig.isSameHost("https://evil.example.com", "dev-api.alvexotech.com"));
        assertFalse(SecurityConfig.isSameHost("https://dev-api.alvexotech.com.evil.com", "dev-api.alvexotech.com"));
        assertFalse(SecurityConfig.isSameHost("http://localhost:4300", "localhost:8083"));
        assertFalse(SecurityConfig.isSameHost("null", "dev-api.alvexotech.com"));
        assertFalse(SecurityConfig.isSameHost("https://dev-api.alvexotech.com", null));
    }
}
