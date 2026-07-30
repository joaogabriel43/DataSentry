package com.datasentry.presentation;

import com.datasentry.application.service.ValidationService;
import com.datasentry.infrastructure.persistence.ValidationRun;
import com.datasentry.infrastructure.persistence.ValidationRunRepository;
import com.datasentry.infrastructure.persistence.ValidationViolation;
import com.datasentry.infrastructure.persistence.ValidationViolationRepository;
import com.datasentry.domain.port.RuleLoader;
import com.datasentry.domain.model.ValidationRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/validations")
public class AdminController {

    private final ValidationService validationService;
    private final ValidationRunRepository validationRunRepository;
    private final ValidationViolationRepository validationViolationRepository;
    private final RuleLoader ruleLoader;

    public AdminController(ValidationService validationService, ValidationRunRepository validationRunRepository, ValidationViolationRepository validationViolationRepository, RuleLoader ruleLoader) {
        this.validationService = validationService;
        this.validationRunRepository = validationRunRepository;
        this.validationViolationRepository = validationViolationRepository;
        this.ruleLoader = ruleLoader;
    }

    @PostMapping("/run")
    public Map<String, Object> runValidations() {
        return validationService.validate();
    }

    @GetMapping("/rules")
    public List<ValidationRule> getRules() {
        return ruleLoader.loadRules();
    }

    @GetMapping("/runs")
    public List<ValidationRun> getRecentRuns() {
        return validationRunRepository.findTop50ByOrderByStartedAtDesc();
    }

    @GetMapping("/runs/{id}/violations")
    public Page<ValidationViolation> getViolations(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return validationViolationRepository.findByRunId(id, PageRequest.of(page, size));
    }
}
