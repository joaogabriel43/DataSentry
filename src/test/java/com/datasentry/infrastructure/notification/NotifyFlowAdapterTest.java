package com.datasentry.infrastructure.notification;

import com.datasentry.domain.port.NotificationPort;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest(properties = {
        "datasentry.notifyflow.url=http://localhost:8080/notify",
        "resilience4j.retry.instances.notifyFlow.maxAttempts=3",
        "resilience4j.retry.instances.notifyFlow.waitDuration=500ms"
})
@WireMockTest(httpPort = 8080)
class NotifyFlowAdapterTest {

    @Autowired
    private NotificationPort notifyFlowAdapter;

    @Test
    void shouldSendAlertSuccessfully() {
        stubFor(post(urlEqualTo("/notify"))
                .willReturn(aResponse().withStatus(200)));

        assertDoesNotThrow(() -> notifyFlowAdapter.sendAlert(1L, "RANGE", "table", "col", 100L));

        verify(1, postRequestedFor(urlEqualTo("/notify")));
    }

    @Test
    void shouldRetryAndFallbackOn500() {
        stubFor(post(urlEqualTo("/notify"))
                .willReturn(aResponse().withStatus(500)));

        assertDoesNotThrow(() -> notifyFlowAdapter.sendAlert(1L, "RANGE", "table", "col", 100L));

        verify(3, postRequestedFor(urlEqualTo("/notify")));
    }
}
