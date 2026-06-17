package com.dustmonitor.service;

import com.dustmonitor.config.DustProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ExhaustFanService {

    private static final Logger log = LoggerFactory.getLogger(ExhaustFanService.class);

    private final DustProperties dustProperties;
    private final RestTemplate restTemplate;
    private final ConcurrentHashMap<String, LocalDateTime> fanActivationTimes = new ConcurrentHashMap<>();

    public ExhaustFanService(DustProperties dustProperties, RestTemplate restTemplate) {
        this.dustProperties = dustProperties;
        this.restTemplate = restTemplate;
    }

    public String activateFan(String areaId) {
        String url = dustProperties.getExhaustFan().getBaseUrl()
                + dustProperties.getExhaustFan().getActivatePath();

        LocalDateTime lastActivation = fanActivationTimes.get(areaId);
        int minIntervalSeconds = 10;
        if (lastActivation != null && lastActivation.plusSeconds(minIntervalSeconds).isAfter(LocalDateTime.now())) {
            log.info("[FAN] Activation skipped for area {} (rate limited, last activation: {})",
                    areaId, lastActivation);
            return "SKIPPED: Rate limited, fan may already be running";
        }

        int maxRetries = 3;
        long backoffMs = 500;
        Exception lastException = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Idempotency-Key", areaId + "-" + System.currentTimeMillis() / 60000);

                Map<String, Object> body = Map.of(
                        "areaId", areaId,
                        "speed", "MAX",
                        "mode", "EMERGENCY",
                        "timestamp", System.currentTimeMillis()
                );

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

                ResponseEntity<String> response = restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        request,
                        String.class
                );

                fanActivationTimes.put(areaId, LocalDateTime.now());
                log.info("[FAN] Exhaust fan activated for area {}, response: {}", areaId, response.getBody());
                return response.getBody();
            } catch (ResourceAccessException e) {
                lastException = e;
                log.warn("[FAN] Attempt {} failed for area {}: {}", attempt, areaId, e.getMessage());
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(backoffMs * (1L << (attempt - 1)));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } catch (Exception e) {
                lastException = e;
                log.error("[FAN] Non-retryable error for area {}: {}", areaId, e.getMessage());
                break;
            }
        }

        log.error("[FAN] All {} attempts failed for area {}: {}", maxRetries, areaId,
                lastException != null ? lastException.getMessage() : "unknown");
        return "ERROR: " + (lastException != null ? lastException.getMessage() : "activation failed");
    }
}
