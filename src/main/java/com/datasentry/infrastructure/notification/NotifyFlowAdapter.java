package com.datasentry.infrastructure.notification;

import com.datasentry.domain.port.NotificationPort;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotifyFlowAdapter implements NotificationPort {
    private static final Logger log = LoggerFactory.getLogger(NotifyFlowAdapter.class);
    private final RestTemplate restTemplate;
    private final String notifyFlowUrl;

    public NotifyFlowAdapter(RestTemplate restTemplate, @Value("${datasentry.notifyflow.url:http://localhost:8080/notify}") String notifyFlowUrl) {
        this.restTemplate = restTemplate;
        this.notifyFlowUrl = notifyFlowUrl;
    }

    @Override
    @Retry(name = "notifyFlow", fallbackMethod = "fallbackAlert")
    public void sendAlert(Long runId, String ruleType, String table, String column, Long totalViolations) {
        log.info("Sending alert to NotifyFlow for runId={} ruleType={}", runId, ruleType);
        Map<String, Object> payload = new HashMap<>();
        payload.put("runId", runId);
        payload.put("ruleType", ruleType);
        payload.put("table", table);
        payload.put("column", column);
        payload.put("totalViolations", totalViolations);
        payload.put("message", "Threshold exceeded!");

        restTemplate.postForObject(notifyFlowUrl, payload, String.class);
        log.info("Alert sent successfully to NotifyFlow");
    }

    public void fallbackAlert(Long runId, String ruleType, String table, String column, Long totalViolations, Throwable t) {
        log.warn("NotifyFlow is unavailable. Fallback alert for runId={} ruleType={}. Reason: {}", runId, ruleType, t.getMessage());
    }
}
