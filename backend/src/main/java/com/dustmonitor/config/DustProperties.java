package com.dustmonitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "dust")
public class DustProperties {

    private Double safetyThreshold = 50.0;
    private Integer consecutiveOverLimit = 3;
    private Integer cooldownSeconds = 60;
    private Double hysteresisPercent = 10.0;
    private Integer confirmSeconds = 30;

    private UdpConfig udp = new UdpConfig();
    private ExhaustFanConfig exhaustFan = new ExhaustFanConfig();

    public Double getSafetyThreshold() { return safetyThreshold; }
    public void setSafetyThreshold(Double safetyThreshold) { this.safetyThreshold = safetyThreshold; }
    public Integer getConsecutiveOverLimit() { return consecutiveOverLimit; }
    public void setConsecutiveOverLimit(Integer consecutiveOverLimit) { this.consecutiveOverLimit = consecutiveOverLimit; }
    public Integer getCooldownSeconds() { return cooldownSeconds; }
    public void setCooldownSeconds(Integer cooldownSeconds) { this.cooldownSeconds = cooldownSeconds; }
    public Double getHysteresisPercent() { return hysteresisPercent; }
    public void setHysteresisPercent(Double hysteresisPercent) { this.hysteresisPercent = hysteresisPercent; }
    public Integer getConfirmSeconds() { return confirmSeconds; }
    public void setConfirmSeconds(Integer confirmSeconds) { this.confirmSeconds = confirmSeconds; }
    public UdpConfig getUdp() { return udp; }
    public void setUdp(UdpConfig udp) { this.udp = udp; }
    public ExhaustFanConfig getExhaustFan() { return exhaustFan; }
    public void setExhaustFan(ExhaustFanConfig exhaustFan) { this.exhaustFan = exhaustFan; }

    public static class UdpConfig {
        private Boolean enabled = true;
        private Integer port = 9876;

        public Boolean getEnabled() { return enabled; }
        public void setEnabled(Boolean enabled) { this.enabled = enabled; }
        public Integer getPort() { return port; }
        public void setPort(Integer port) { this.port = port; }
    }

    public static class ExhaustFanConfig {
        private String baseUrl = "http://localhost:9090";
        private String activatePath = "/api/fan/activate";
        private Integer timeoutSeconds = 5;

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getActivatePath() { return activatePath; }
        public void setActivatePath(String activatePath) { this.activatePath = activatePath; }
        public Integer getTimeoutSeconds() { return timeoutSeconds; }
        public void setTimeoutSeconds(Integer timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    }
}
