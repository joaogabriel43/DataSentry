package com.datasentry.application.service;

import com.datasentry.domain.model.ValidationRule;
import com.datasentry.domain.port.RuleLoader;
import com.datasentry.infrastructure.persistence.ValidationRun;
import com.datasentry.infrastructure.persistence.ValidationRunRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ValidationService {
    private static final Logger log = LoggerFactory.getLogger(ValidationService.class);

    private final RuleLoader ruleLoader;
    private final JobLauncher jobLauncher;
    private final Job validationJob;
    private final ValidationRunRepository validationRunRepository;

    public ValidationService(RuleLoader ruleLoader, JobLauncher jobLauncher, Job validationJob, ValidationRunRepository validationRunRepository) {
        this.ruleLoader = ruleLoader;
        this.jobLauncher = jobLauncher;
        this.validationJob = validationJob;
        this.validationRunRepository = validationRunRepository;
    }

    public Map<String, Object> validate() {
        log.info("Starting validation process via Spring Batch...");
        List<ValidationRule> rules = ruleLoader.loadRules();
        
        int jobsLaunched = 0;

        for (ValidationRule rule : rules) {
            log.info("Launching job for ruleType={} for table={} column={}", rule.ruleType(), rule.table(), rule.column());
            
            ValidationRun run = new ValidationRun(rule.table(), rule.ruleType().name(), rule.column(), rule.severity(), "RUNNING", Instant.now());
            run = validationRunRepository.save(run);
            
            JobParametersBuilder paramsBuilder = new JobParametersBuilder()
                    .addString("runUuid", UUID.randomUUID().toString()) // ensure uniqueness
                    .addLong("runId", run.getId())
                    .addString("table", rule.table())
                    .addString("column", rule.column())
                    .addString("ruleType", rule.ruleType().name());

            if (rule.min() != null) paramsBuilder.addDouble("min", rule.min());
            if (rule.max() != null) paramsBuilder.addDouble("max", rule.max());
            if (rule.pattern() != null) paramsBuilder.addString("pattern", rule.pattern());
            if (rule.zScoreThreshold() != null) paramsBuilder.addDouble("zScoreThreshold", rule.zScoreThreshold());
            if (rule.windowDays() != null) paramsBuilder.addLong("windowDays", rule.windowDays().longValue());
            if (rule.alertThreshold() != null) paramsBuilder.addLong("alertThreshold", rule.alertThreshold());
            if (rule.dateColumn() != null) paramsBuilder.addString("dateColumn", rule.dateColumn());

            try {
                jobLauncher.run(validationJob, paramsBuilder.toJobParameters());
                jobsLaunched++;
            } catch (Exception e) {
                log.error("Failed to launch job for rule {}", rule, e);
                run.setStatus("FAILED");
                run.setFinishedAt(Instant.now());
                validationRunRepository.save(run);
            }
        }
        
        log.info("Validation process finished. Launched jobs: {}", jobsLaunched);
        Map<String, Object> result = new HashMap<>();
        result.put("status", "SUCCESS");
        result.put("jobsLaunched", jobsLaunched);
        return result;
    }
}
