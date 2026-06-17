package com.dustmonitor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "danger_record")
public class DangerRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String areaId;

    @Column(nullable = false)
    private Double peakConcentration;

    @Column(nullable = false)
    private Integer consecutiveOverCount;

    @Column(nullable = false)
    private Boolean fanActivated;

    @Column(nullable = false)
    private LocalDateTime triggeredAt;

    private String fanResponse;

    public DangerRecord() {}

    public DangerRecord(Long id, String areaId, Double peakConcentration, Integer consecutiveOverCount,
                        Boolean fanActivated, LocalDateTime triggeredAt, String fanResponse) {
        this.id = id;
        this.areaId = areaId;
        this.peakConcentration = peakConcentration;
        this.consecutiveOverCount = consecutiveOverCount;
        this.fanActivated = fanActivated;
        this.triggeredAt = triggeredAt;
        this.fanResponse = fanResponse;
    }

    public static DangerRecordBuilder builder() {
        return new DangerRecordBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAreaId() { return areaId; }
    public void setAreaId(String areaId) { this.areaId = areaId; }
    public Double getPeakConcentration() { return peakConcentration; }
    public void setPeakConcentration(Double peakConcentration) { this.peakConcentration = peakConcentration; }
    public Integer getConsecutiveOverCount() { return consecutiveOverCount; }
    public void setConsecutiveOverCount(Integer consecutiveOverCount) { this.consecutiveOverCount = consecutiveOverCount; }
    public Boolean getFanActivated() { return fanActivated; }
    public void setFanActivated(Boolean fanActivated) { this.fanActivated = fanActivated; }
    public LocalDateTime getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(LocalDateTime triggeredAt) { this.triggeredAt = triggeredAt; }
    public String getFanResponse() { return fanResponse; }
    public void setFanResponse(String fanResponse) { this.fanResponse = fanResponse; }

    public static class DangerRecordBuilder {
        private Long id;
        private String areaId;
        private Double peakConcentration;
        private Integer consecutiveOverCount;
        private Boolean fanActivated;
        private LocalDateTime triggeredAt;
        private String fanResponse;

        public DangerRecordBuilder id(Long id) { this.id = id; return this; }
        public DangerRecordBuilder areaId(String areaId) { this.areaId = areaId; return this; }
        public DangerRecordBuilder peakConcentration(Double peakConcentration) { this.peakConcentration = peakConcentration; return this; }
        public DangerRecordBuilder consecutiveOverCount(Integer consecutiveOverCount) { this.consecutiveOverCount = consecutiveOverCount; return this; }
        public DangerRecordBuilder fanActivated(Boolean fanActivated) { this.fanActivated = fanActivated; return this; }
        public DangerRecordBuilder triggeredAt(LocalDateTime triggeredAt) { this.triggeredAt = triggeredAt; return this; }
        public DangerRecordBuilder fanResponse(String fanResponse) { this.fanResponse = fanResponse; return this; }

        public DangerRecord build() {
            return new DangerRecord(id, areaId, peakConcentration, consecutiveOverCount,
                    fanActivated, triggeredAt, fanResponse);
        }
    }
}
