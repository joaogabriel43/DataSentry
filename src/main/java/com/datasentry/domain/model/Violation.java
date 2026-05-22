package com.datasentry.domain.model;

import java.time.Instant;

public record Violation(
    String table,
    String column,
    String primaryKeyValue,
    String violatedValue,
    RuleType ruleType,
    Instant detectedAt
) {
}
