package com.datasentry.presentation;

import com.datasentry.application.service.ValidationService;
import com.datasentry.infrastructure.persistence.ValidationRun;
import com.datasentry.infrastructure.persistence.ValidationRunRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/validations")
public class AdminController {

    private final ValidationService validationService;
    private final ValidationRunRepository validationRunRepository;

    public AdminController(ValidationService validationService, ValidationRunRepository validationRunRepository) {
        this.validationService = validationService;
        this.validationRunRepository = validationRunRepository;
    }

    @PostMapping("/run")
    public Map<String, Object> runValidations() {
        return validationService.validate();
    }

    @GetMapping("/runs")
    public List<ValidationRun> getRecentRuns() {
        return validationRunRepository.findTop50ByOrderByStartedAtDesc();
    }
}
