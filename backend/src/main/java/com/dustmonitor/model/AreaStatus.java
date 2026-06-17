package com.dustmonitor.model;

import java.time.LocalDateTime;

public class AreaStatus {

    private String areaId;
    private String areaName;
    private Integer row;
    private Integer col;
    private Double currentConcentration;
    private String status;
    private Integer consecutiveOverCount;
    private LocalDateTime lastUpdate;
    private Boolean inCooldown;
    private LocalDateTime lastAlertTime;
    private String internalState;

    public AreaStatus() {}

    public AreaStatus(String areaId, String areaName, Integer row, Integer col,
                      Double currentConcentration, String status, Integer consecutiveOverCount,
                      LocalDateTime lastUpdate, Boolean inCooldown, LocalDateTime lastAlertTime,
                      String internalState) {
        this.areaId = areaId;
        this.areaName = areaName;
        this.row = row;
        this.col = col;
        this.currentConcentration = currentConcentration;
        this.status = status;
        this.consecutiveOverCount = consecutiveOverCount;
        this.lastUpdate = lastUpdate;
        this.inCooldown = inCooldown;
        this.lastAlertTime = lastAlertTime;
        this.internalState = internalState;
    }

    public static AreaStatusBuilder builder() {
        return new AreaStatusBuilder();
    }

    public String getAreaId() { return areaId; }
    public void setAreaId(String areaId) { this.areaId = areaId; }
    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
    public Integer getRow() { return row; }
    public void setRow(Integer row) { this.row = row; }
    public Integer getCol() { return col; }
    public void setCol(Integer col) { this.col = col; }
    public Double getCurrentConcentration() { return currentConcentration; }
    public void setCurrentConcentration(Double currentConcentration) { this.currentConcentration = currentConcentration; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getConsecutiveOverCount() { return consecutiveOverCount; }
    public void setConsecutiveOverCount(Integer consecutiveOverCount) { this.consecutiveOverCount = consecutiveOverCount; }
    public LocalDateTime getLastUpdate() { return lastUpdate; }
    public void setLastUpdate(LocalDateTime lastUpdate) { this.lastUpdate = lastUpdate; }
    public Boolean getInCooldown() { return inCooldown; }
    public void setInCooldown(Boolean inCooldown) { this.inCooldown = inCooldown; }
    public LocalDateTime getLastAlertTime() { return lastAlertTime; }
    public void setLastAlertTime(LocalDateTime lastAlertTime) { this.lastAlertTime = lastAlertTime; }
    public String getInternalState() { return internalState; }
    public void setInternalState(String internalState) { this.internalState = internalState; }

    public static class AreaStatusBuilder {
        private String areaId;
        private String areaName;
        private Integer row;
        private Integer col;
        private Double currentConcentration;
        private String status;
        private Integer consecutiveOverCount;
        private LocalDateTime lastUpdate;
        private Boolean inCooldown;
        private LocalDateTime lastAlertTime;
        private String internalState;

        public AreaStatusBuilder areaId(String areaId) { this.areaId = areaId; return this; }
        public AreaStatusBuilder areaName(String areaName) { this.areaName = areaName; return this; }
        public AreaStatusBuilder row(Integer row) { this.row = row; return this; }
        public AreaStatusBuilder col(Integer col) { this.col = col; return this; }
        public AreaStatusBuilder currentConcentration(Double currentConcentration) { this.currentConcentration = currentConcentration; return this; }
        public AreaStatusBuilder status(String status) { this.status = status; return this; }
        public AreaStatusBuilder consecutiveOverCount(Integer consecutiveOverCount) { this.consecutiveOverCount = consecutiveOverCount; return this; }
        public AreaStatusBuilder lastUpdate(LocalDateTime lastUpdate) { this.lastUpdate = lastUpdate; return this; }
        public AreaStatusBuilder inCooldown(Boolean inCooldown) { this.inCooldown = inCooldown; return this; }
        public AreaStatusBuilder lastAlertTime(LocalDateTime lastAlertTime) { this.lastAlertTime = lastAlertTime; return this; }
        public AreaStatusBuilder internalState(String internalState) { this.internalState = internalState; return this; }

        public AreaStatus build() {
            return new AreaStatus(areaId, areaName, row, col, currentConcentration, status,
                    consecutiveOverCount, lastUpdate, inCooldown, lastAlertTime, internalState);
        }
    }
}
