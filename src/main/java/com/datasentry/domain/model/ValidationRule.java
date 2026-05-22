package com.datasentry.domain.model;

public record ValidationRule(
    String table,
    String column,
    RuleType ruleType,
    String severity,
    Double min,
    Double max,
    String pattern,
    Double zScoreThreshold,
    Integer windowDays,
    Long alertThreshold,
    String dateColumn
) {
}
