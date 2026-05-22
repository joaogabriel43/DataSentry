package com.datasentry.application.schedule;

import com.datasentry.application.service.ValidationService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class ValidationJobScheduler {

    private final ValidationService validationService;

    public ValidationJobScheduler(ValidationService validationService) {
        this.validationService = validationService;
    }

    @Scheduled(cron = "${datasentry.schedule.cron:-}")
    public void runScheduledValidations() {
        validationService.validate();
    }
}
