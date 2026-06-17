package com.dustmonitor.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_data")
public class SensorData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String areaId;

    @Column(nullable = false)
    private Double concentration;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private Boolean exceeded;

    public SensorData() {}

    public SensorData(Long id, String areaId, Double concentration, LocalDateTime timestamp, Boolean exceeded) {
        this.id = id;
        this.areaId = areaId;
        this.concentration = concentration;
        this.timestamp = timestamp;
        this.exceeded = exceeded;
    }

    public static SensorDataBuilder builder() {
        return new SensorDataBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAreaId() { return areaId; }
    public void setAreaId(String areaId) { this.areaId = areaId; }
    public Double getConcentration() { return concentration; }
    public void setConcentration(Double concentration) { this.concentration = concentration; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public Boolean getExceeded() { return exceeded; }
    public void setExceeded(Boolean exceeded) { this.exceeded = exceeded; }

    public static class SensorDataBuilder {
        private Long id;
        private String areaId;
        private Double concentration;
        private LocalDateTime timestamp;
        private Boolean exceeded;

        public SensorDataBuilder id(Long id) { this.id = id; return this; }
        public SensorDataBuilder areaId(String areaId) { this.areaId = areaId; return this; }
        public SensorDataBuilder concentration(Double concentration) { this.concentration = concentration; return this; }
        public SensorDataBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public SensorDataBuilder exceeded(Boolean exceeded) { this.exceeded = exceeded; return this; }

        public SensorData build() {
            return new SensorData(id, areaId, concentration, timestamp, exceeded);
        }
    }
}
