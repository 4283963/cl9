package com.dustmonitor.config;

import com.dustmonitor.service.DustMonitorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DataCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(DataCleanupScheduler.class);

    private final DustMonitorService dustMonitorService;

    public DataCleanupScheduler(DustMonitorService dustMonitorService) {
        this.dustMonitorService = dustMonitorService;
    }

    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupOldData() {
        log.info("Starting scheduled cleanup of old sensor data...");
        dustMonitorService.cleanupOldData();
    }
}
