package com.datasentry.application.service;

import com.datasentry.domain.model.ValidationResult;
import com.datasentry.domain.model.ValidationRule;
import com.datasentry.domain.port.RuleLoader;
import com.datasentry.domain.port.ValidationExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ValidationService {
    private static final Logger log = LoggerFactory.getLogger(ValidationService.class);

    private final RuleLoader ruleLoader;
    private final List<ValidationExecutor> executors;

    public ValidationService(RuleLoader ruleLoader, List<ValidationExecutor> executors) {
        this.ruleLoader = ruleLoader;
        this.executors = executors;
    }

    public List<ValidationResult> validate() {
        log.info("Starting validation process...");
        List<ValidationRule> rules = ruleLoader.loadRules();
        List<ValidationResult> results = new ArrayList<>();

        for (ValidationRule rule : rules) {
            log.info("Evaluating ruleType={} for table={} column={}", rule.ruleType(), rule.table(), rule.column());
            boolean executed = false;
            for (ValidationExecutor executor : executors) {
                if (executor.supports(rule)) {
                    ValidationResult result = executor.execute(rule);
                    results.add(result);
                    executed = true;
                    log.info("Validation completed. Rule: {}, Violations: {}, Total Checked: {}", 
                            rule.ruleType(), result.violations().size(), result.totalChecked());
                    break;
                }
            }
            if (!executed) {
                log.warn("No executor found for ruleType={}", rule.ruleType());
            }
        }
        
        log.info("Validation process finished. Executed rules: {}", results.size());
        return results;
    }
}
