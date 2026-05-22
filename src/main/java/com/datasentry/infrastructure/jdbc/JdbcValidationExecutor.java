package com.datasentry.infrastructure.jdbc;

import com.datasentry.domain.model.RuleType;
import com.datasentry.domain.model.ValidationResult;
import com.datasentry.domain.model.ValidationRule;
import com.datasentry.domain.model.Violation;
import com.datasentry.domain.port.ValidationExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class JdbcValidationExecutor implements ValidationExecutor {
    private static final Logger log = LoggerFactory.getLogger(JdbcValidationExecutor.class);
    
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcValidationExecutor(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean supports(ValidationRule rule) {
        return rule.ruleType() == RuleType.NULLABILITY || rule.ruleType() == RuleType.RANGE;
    }

    @Override
    public ValidationResult execute(ValidationRule rule) {
        log.info("Executing JDBC validation for rule: table={} column={} ruleType={}", 
            rule.table(), rule.column(), rule.ruleType());
            
        long totalChecked = getTotalChecked(rule.table());
        List<Violation> violations = new ArrayList<>();
        
        if (rule.ruleType() == RuleType.NULLABILITY) {
            violations = executeNullability(rule);
        } else if (rule.ruleType() == RuleType.RANGE) {
            violations = executeRange(rule);
        }
        
        return new ValidationResult(rule, violations, totalChecked, Instant.now());
    }
    
    private long getTotalChecked(String table) {
        String sql = "SELECT COUNT(*) FROM " + table;
        try {
            Long count = jdbcTemplate.getJdbcTemplate().queryForObject(sql, Long.class);
            return count != null ? count : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    private List<Violation> executeNullability(ValidationRule rule) {
        String sql = "SELECT id FROM " + rule.table() + " WHERE " + rule.column() + " IS NULL";
        List<Map<String, Object>> rows = jdbcTemplate.getJdbcTemplate().queryForList(sql);
        
        List<Violation> violations = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String pkValue = row.get("id") != null ? row.get("id").toString() : "UNKNOWN";
            violations.add(new Violation(
                rule.table(), 
                rule.column(), 
                pkValue, 
                "NULL", 
                rule.ruleType(), 
                Instant.now()
            ));
        }
        return violations;
    }

    private List<Violation> executeRange(ValidationRule rule) {
        List<Violation> violations = new ArrayList<>();
        if (rule.min() == null && rule.max() == null) {
            return violations; // invalid rule configuration
        }
        
        StringBuilder sql = new StringBuilder("SELECT id, ");
        sql.append(rule.column());
        sql.append(" FROM ").append(rule.table()).append(" WHERE ");
        
        if (rule.min() != null && rule.max() != null) {
            sql.append(rule.column()).append(" < ").append(rule.min());
            sql.append(" OR ").append(rule.column()).append(" > ").append(rule.max());
        } else if (rule.min() != null) {
            sql.append(rule.column()).append(" < ").append(rule.min());
        } else {
            sql.append(rule.column()).append(" > ").append(rule.max());
        }
        
        List<Map<String, Object>> rows = jdbcTemplate.getJdbcTemplate().queryForList(sql.toString());
        for (Map<String, Object> row : rows) {
            String pkValue = row.get("id") != null ? row.get("id").toString() : "UNKNOWN";
            String violatedValue = row.get(rule.column()) != null ? row.get(rule.column()).toString() : "NULL";
            
            violations.add(new Violation(
                rule.table(), 
                rule.column(), 
                pkValue, 
                violatedValue, 
                rule.ruleType(), 
                Instant.now()
            ));
        }
        return violations;
    }
}
