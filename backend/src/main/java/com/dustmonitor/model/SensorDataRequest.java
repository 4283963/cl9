package com.dustmonitor.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SensorDataRequest {

    @NotBlank(message = "areaId is required")
    private String areaId;

    @NotNull(message = "concentration is required")
    private Double concentration;

    public SensorDataRequest() {}

    public SensorDataRequest(String areaId, Double concentration) {
        this.areaId = areaId;
        this.concentration = concentration;
    }

    public String getAreaId() { return areaId; }
    public void setAreaId(String areaId) { this.areaId = areaId; }
    public Double getConcentration() { return concentration; }
    public void setConcentration(Double concentration) { this.concentration = concentration; }
}
