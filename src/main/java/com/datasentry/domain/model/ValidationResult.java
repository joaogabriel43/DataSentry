package com.datasentry.domain.model;

import java.time.Instant;
import java.util.List;

public record ValidationResult(
    ValidationRule rule,
    List<Violation> violations,
    long totalChecked,
    Instant executedAt
) {
}
