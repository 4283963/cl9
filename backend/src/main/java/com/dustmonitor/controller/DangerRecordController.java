package com.dustmonitor.controller;

import com.dustmonitor.model.DangerRecord;
import com.dustmonitor.service.DustMonitorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/danger")
public class DangerRecordController {

    private final DustMonitorService dustMonitorService;

    public DangerRecordController(DustMonitorService dustMonitorService) {
        this.dustMonitorService = dustMonitorService;
    }

    @GetMapping("/records")
    public List<DangerRecord> getDangerRecords(
            @RequestParam(required = false) String areaId) {
        return dustMonitorService.getDangerRecords(areaId);
    }
}
