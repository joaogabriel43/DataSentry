package com.datasentry.application.batch;

import net.ttddyy.dsproxy.QueryCountHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class BatchStressIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withInitScript("batch-init.sql");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("datasentry.rules.path", () -> "classpath:rules/stress-rules.yaml");
        registry.add("spring.datasource.decorator.datasource-proxy.count-query", () -> "true");
    }

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        QueryCountHolder.clear();
    }

    @Test
    void shouldProcess10kRecordsWithBatchInserts() throws Exception {
        mockMvc.perform(post("/admin/validations/run"))
                .andExpect(status().isOk());

        long insertQueries = QueryCountHolder.getGrandTotal().getInsert();
        
        System.out.println("Insert Queries: " + insertQueries);
        
        // We have 1000 violations. Chunk size is 1000. So max 1 or 2 batch inserts for violations.
        // There are also JPA inserts for ValidationRun (1 insert).
        // If it wasn't batching, it would be 1000 inserts.
        assertTrue(insertQueries < 50, "Inserts should be batched! Got " + insertQueries);
    }
}
