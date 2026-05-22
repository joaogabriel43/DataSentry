package com.datasentry.domain.port;

import com.datasentry.domain.model.ValidationResult;
import com.datasentry.domain.model.ValidationRule;

public interface ValidationExecutor {
    ValidationResult execute(ValidationRule rule);
    boolean supports(ValidationRule rule);
}
