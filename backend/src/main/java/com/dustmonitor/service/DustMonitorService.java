package com.dustmonitor.service;

import com.dustmonitor.config.DustProperties;
import com.dustmonitor.config.SensorAreaConfig;
import com.dustmonitor.model.AreaStatus;
import com.dustmonitor.model.DangerRecord;
import com.dustmonitor.model.SensorData;
import com.dustmonitor.repository.DangerRecordRepository;
import com.dustmonitor.repository.SensorDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class DustMonitorService {

    private static final Logger log = LoggerFactory.getLogger(DustMonitorService.class);

    private final SensorDataRepository sensorDataRepository;
    private final DangerRecordRepository dangerRecordRepository;
    private final ExhaustFanService exhaustFanService;
    private final DustProperties dustProperties;
    private final SensorAreaConfig sensorAreaConfig;

    private final ConcurrentHashMap<String, Integer> consecutiveOverCountMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Double> latestConcentrationMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LocalDateTime> latestTimestampMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LocalDateTime> lastAlertTimeMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, String> currentStateMap = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public DustMonitorService(SensorDataRepository sensorDataRepository,
                              DangerRecordRepository dangerRecordRepository,
                              ExhaustFanService exhaustFanService,
                              DustProperties dustProperties,
                              SensorAreaConfig sensorAreaConfig) {
        this.sensorDataRepository = sensorDataRepository;
        this.dangerRecordRepository = dangerRecordRepository;
        this.exhaustFanService = exhaustFanService;
        this.dustProperties = dustProperties;
        this.sensorAreaConfig = sensorAreaConfig;
    }

    public SensorData ingestSensorData(String areaId, Double concentration) {
        LocalDateTime now = LocalDateTime.now();
        double threshold = dustProperties.getSafetyThreshold();
        double hysteresis = threshold * (dustProperties.getHysteresisPercent() / 100.0);
        double upperThreshold = threshold + hysteresis;
        double lowerThreshold = threshold - hysteresis;

        String previousState = currentStateMap.getOrDefault(areaId, "UNDER");
        String currentState;
        if (concentration > upperThreshold) {
            currentState = "OVER";
        } else if (concentration < lowerThreshold) {
            currentState = "UNDER";
        } else {
            currentState = previousState;
        }
        currentStateMap.put(areaId, currentState);

        boolean exceeded = concentration > threshold;

        SensorData data = SensorData.builder()
                .areaId(areaId)
                .concentration(concentration)
                .timestamp(now)
                .exceeded(exceeded)
                .build();
        sensorDataRepository.save(data);

        latestConcentrationMap.put(areaId, concentration);
        latestTimestampMap.put(areaId, now);

        if ("OVER".equals(currentState)) {
            int count = consecutiveOverCountMap.merge(areaId, 1, Integer::sum);
            log.warn("[ALERT] Area {} concentration {:.2f} exceeds threshold {:.2f}, consecutive count: {}",
                    areaId, concentration, dustProperties.getSafetyThreshold(), count);

            if (count >= dustProperties.getConsecutiveOverLimit()) {
                LocalDateTime lastAlert = lastAlertTimeMap.get(areaId);
                int cooldown = dustProperties.getCooldownSeconds();
                boolean inCooldown = lastAlert != null &&
                        lastAlert.plusSeconds(cooldown).isAfter(now);

                if (!inCooldown) {
                    triggerSafetyAction(areaId, concentration, count);
                    lastAlertTimeMap.put(areaId, now);
                } else {
                    log.warn("[COOLDOWN] Area {} is in cooldown ({}s), skipping fan activation",
                            areaId, cooldown);
                }
                consecutiveOverCountMap.put(areaId, 0);
            }
        } else if ("UNDER".equals(currentState)) {
            consecutiveOverCountMap.put(areaId, 0);
        }

        broadcastStatus();
        return data;
    }

    private void triggerSafetyAction(String areaId, Double peakConcentration, int overCount) {
        log.error("[DANGER] Area {} exceeded threshold {} consecutive times! Triggering safety action!",
                areaId, overCount);

        String fanResponse = exhaustFanService.activateFan(areaId);

        DangerRecord record = DangerRecord.builder()
                .areaId(areaId)
                .peakConcentration(peakConcentration)
                .consecutiveOverCount(overCount)
                .fanActivated(true)
                .triggeredAt(LocalDateTime.now())
                .fanResponse(fanResponse)
                .build();
        dangerRecordRepository.save(record);

        log.info("[DANGER] Danger record saved for area {}, fan activation response: {}", areaId, fanResponse);
    }

    public List<AreaStatus> getAllAreaStatuses() {
        List<AreaStatus> statuses = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        int cooldown = dustProperties.getCooldownSeconds();

        for (SensorAreaConfig.AreaInfo area : sensorAreaConfig.getAreas()) {
            String areaId = area.getId();
            Double concentration = latestConcentrationMap.getOrDefault(areaId, 0.0);
            LocalDateTime lastUpdate = latestTimestampMap.get(areaId);
            int overCount = consecutiveOverCountMap.getOrDefault(areaId, 0);
            LocalDateTime lastAlert = lastAlertTimeMap.get(areaId);
            boolean inCooldown = lastAlert != null && lastAlert.plusSeconds(cooldown).isAfter(now);
            String internalState = currentStateMap.getOrDefault(areaId, "UNDER");

            String status;
            if (concentration <= dustProperties.getSafetyThreshold() * 0.5) {
                status = "NORMAL";
            } else if (concentration <= dustProperties.getSafetyThreshold()) {
                status = "WARNING";
            } else if (overCount >= dustProperties.getConsecutiveOverLimit() || inCooldown) {
                status = "DANGER";
            } else {
                status = "ALERT";
            }

            statuses.add(AreaStatus.builder()
                    .areaId(areaId)
                    .areaName(area.getName())
                    .row(area.getRow())
                    .col(area.getCol())
                    .currentConcentration(concentration)
                    .status(status)
                    .consecutiveOverCount(overCount)
                    .lastUpdate(lastUpdate)
                    .inCooldown(inCooldown)
                    .lastAlertTime(lastAlert)
                    .internalState(internalState)
                    .build());
        }
        return statuses;
    }

    public SseEmitter createEmitter() {
        SseEmitter emitter = new SseEmitter(600_000L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));

        try {
            emitter.send(SseEmitter.event()
                    .name("status")
                    .data(getAllAreaStatuses()));
        } catch (IOException e) {
            emitters.remove(emitter);
        }
        return emitter;
    }

    private void broadcastStatus() {
        List<AreaStatus> statuses = getAllAreaStatuses();
        List<SseEmitter> deadEmitters = new ArrayList<>();
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("status")
                        .data(statuses));
            } catch (IOException e) {
                deadEmitters.add(emitter);
            }
        }
        emitters.removeAll(deadEmitters);
    }

    public List<DangerRecord> getDangerRecords(String areaId) {
        if (areaId != null && !areaId.isBlank()) {
            return dangerRecordRepository.findByAreaIdOrderByTriggeredAtDesc(areaId);
        }
        return dangerRecordRepository.findAllByOrderByTriggeredAtDesc();
    }

    public void cleanupOldData() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        sensorDataRepository.deleteByTimestampBefore(cutoff);
        log.info("Cleaned up sensor data older than {}", cutoff);
    }
}
