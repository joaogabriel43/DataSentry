package com.datasentry.domain.port;

import com.datasentry.domain.model.ValidationRule;
import java.util.List;

public interface RuleLoader {
    List<ValidationRule> loadRules();
}
