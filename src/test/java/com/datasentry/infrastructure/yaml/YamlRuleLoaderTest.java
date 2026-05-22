package com.datasentry.infrastructure.yaml;

import com.datasentry.domain.model.RuleType;
import com.datasentry.domain.model.ValidationRule;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.DoubleRange;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class YamlRuleLoaderTest {

    @Test
    void shouldLoadValidYaml() {
        String yamlContent = """
            rules:
              - table: customers
                column: email
                ruleType: NULLABILITY
                severity: ERROR
              - table: products
                column: price
                ruleType: RANGE
                min: 0.01
                max: 1000.0
            """;
            
        ResourceLoader mockLoader = mock(ResourceLoader.class);
        Resource mockResource = new ByteArrayResource(yamlContent.getBytes(StandardCharsets.UTF_8));
        when(mockLoader.getResource("test.yaml")).thenReturn(mockResource);
        
        YamlRuleLoader loader = new YamlRuleLoader("test.yaml", mockLoader);
        List<ValidationRule> rules = loader.loadRules();
        
        assertEquals(2, rules.size());
        assertEquals("customers", rules.get(0).table());
        assertEquals(RuleType.NULLABILITY, rules.get(0).ruleType());
        
        assertEquals("products", rules.get(1).table());
        assertEquals(RuleType.RANGE, rules.get(1).ruleType());
        assertEquals(0.01, rules.get(1).min());
        assertEquals(1000.0, rules.get(1).max());
    }

    @Property
    void anyValidStringValuesShouldNotCrashParser(
            @ForAll @AlphaChars @StringLength(min = 1, max = 20) String table,
            @ForAll @AlphaChars @StringLength(min = 1, max = 20) String column,
            @ForAll @DoubleRange(min = -100.0, max = 100.0) Double min) {
            
        String yamlContent = String.format(Locale.US, """
            rules:
              - table: %s
                column: %s
                ruleType: RANGE
                min: %f
            """, table, column, min);
            
        ResourceLoader mockLoader = mock(ResourceLoader.class);
        Resource mockResource = new ByteArrayResource(yamlContent.getBytes(StandardCharsets.UTF_8));
        when(mockLoader.getResource("test.yaml")).thenReturn(mockResource);
        
        YamlRuleLoader loader = new YamlRuleLoader("test.yaml", mockLoader);
        
        assertDoesNotThrow(() -> {
            List<ValidationRule> rules = loader.loadRules();
            assertNotNull(rules);
            assertEquals(1, rules.size());
        });
    }
}
