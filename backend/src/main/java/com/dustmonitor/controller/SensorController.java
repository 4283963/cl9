package com.dustmonitor.controller;

import com.dustmonitor.model.SensorData;
import com.dustmonitor.model.SensorDataRequest;
import com.dustmonitor.service.DustMonitorService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sensor")
public class SensorController {

    private static final Logger log = LoggerFactory.getLogger(SensorController.class);

    private final DustMonitorService dustMonitorService;

    public SensorController(DustMonitorService dustMonitorService) {
        this.dustMonitorService = dustMonitorService;
    }

    @PostMapping("/data")
    public ResponseEntity<Map<String, Object>> receiveSensorData(
            @Valid @RequestBody SensorDataRequest request) {
        log.debug("Received sensor data: areaId={}, concentration={}",
                request.getAreaId(), request.getConcentration());

        SensorData saved = dustMonitorService.ingestSensorData(
                request.getAreaId(), request.getConcentration());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "id", saved.getId(),
                "areaId", saved.getAreaId(),
                "concentration", saved.getConcentration(),
                "exceeded", saved.getExceeded(),
                "timestamp", saved.getTimestamp()
        ));
    }

    @PostMapping("/batch")
    public ResponseEntity<Map<String, Object>> receiveBatchData(
            @Valid @RequestBody List<SensorDataRequest> requests) {
        log.debug("Received batch sensor data: {} records", requests.size());

        List<SensorData> results = new ArrayList<>();
        for (SensorDataRequest request : requests) {
            results.add(dustMonitorService.ingestSensorData(
                    request.getAreaId(), request.getConcentration()));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "count", results.size()
        ));
    }
}
