package com.datasentry.domain.port;

public interface NotificationPort {
    void sendAlert(Long runId, String ruleType, String table, String column, Long totalViolations);
}
