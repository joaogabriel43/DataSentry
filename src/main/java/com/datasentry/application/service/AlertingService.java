package com.datasentry.application.service;

import com.datasentry.domain.port.NotificationPort;
import com.datasentry.infrastructure.persistence.ValidationRun;
import com.datasentry.infrastructure.persistence.ValidationRunRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Service;

@Service
public class AlertingService implements JobExecutionListener {
    private static final Logger log = LoggerFactory.getLogger(AlertingService.class);
    private final ValidationRunRepository validationRunRepository;
    private final NotificationPort notificationPort;

    public AlertingService(ValidationRunRepository validationRunRepository, NotificationPort notificationPort) {
        this.validationRunRepository = validationRunRepository;
        this.notificationPort = notificationPort;
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Long runId = jobExecution.getJobParameters().getLong("runId");
        Long alertThreshold = jobExecution.getJobParameters().getLong("alertThreshold");

        if (runId != null && alertThreshold != null && alertThreshold > 0) {
            ValidationRun run = validationRunRepository.findById(runId).orElse(null);
            if (run != null && run.getTotalViolations() != null && run.getTotalViolations() > alertThreshold) {
                log.info("Alert threshold breached for runId={}. Expected <= {} but got {}", runId, alertThreshold, run.getTotalViolations());
                notificationPort.sendAlert(runId, run.getRuleType(), run.getTableName(), run.getColumnName(), run.getTotalViolations());
            }
        }
    }
}
