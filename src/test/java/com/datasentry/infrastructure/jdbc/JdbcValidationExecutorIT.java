package com.datasentry.infrastructure.jdbc;

import com.datasentry.domain.model.RuleType;
import com.datasentry.domain.model.ValidationResult;
import com.datasentry.domain.model.ValidationRule;
import com.datasentry.domain.model.Violation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class JdbcValidationExecutorIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withInitScript("init.sql");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    private JdbcValidationExecutor executor;

    @BeforeEach
    void setUp() {
        executor = new JdbcValidationExecutor(jdbcTemplate);
    }

    @Test
    void shouldDetectNullabilityViolations() {
        ValidationRule rule = new ValidationRule("customers", "email", RuleType.NULLABILITY, "ERROR", null, null, null);
        
        ValidationResult result = executor.execute(rule);
        
        assertNotNull(result);
        assertEquals(2, result.totalChecked());
        
        List<Violation> violations = result.violations();
        assertEquals(1, violations.size());
        
        Violation violation = violations.get(0);
        assertEquals("customers", violation.table());
        assertEquals("email", violation.column());
        assertEquals("NULL", violation.violatedValue());
    }

    @Test
    void shouldDetectRangeViolations() {
        ValidationRule rule = new ValidationRule("products", "price", RuleType.RANGE, "ERROR", 0.01, null, null);
        
        ValidationResult result = executor.execute(rule);
        
        assertEquals(2, result.totalChecked());
        assertEquals(1, result.violations().size());
        
        Violation violation = result.violations().get(0);
        assertEquals("products", violation.table());
        assertEquals("price", violation.column());
        // Numeric mapping returns something like -5.00
        assertTrue(violation.violatedValue().startsWith("-5"));
    }
    
    @Test
    void shouldDetectRangeViolationsWithMax() {
        ValidationRule rule = new ValidationRule("orders", "quantity", RuleType.RANGE, "WARNING", 1.0, 1000.0, null);
        
        ValidationResult result = executor.execute(rule);
        
        assertEquals(3, result.totalChecked());
        assertEquals(2, result.violations().size());
    }
}
