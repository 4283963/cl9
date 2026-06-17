package com.dustmonitor.controller;

import com.dustmonitor.model.AreaStatus;
import com.dustmonitor.service.DustMonitorService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {

    private final DustMonitorService dustMonitorService;

    public MonitorController(DustMonitorService dustMonitorService) {
        this.dustMonitorService = dustMonitorService;
    }

    @GetMapping("/status")
    public List<AreaStatus> getAllStatuses() {
        return dustMonitorService.getAllAreaStatuses();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamStatus() {
        return dustMonitorService.createEmitter();
    }
}
