package com.alvexo.adminportal.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
