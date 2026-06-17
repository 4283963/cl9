package com.dustmonitor.udp;

import com.dustmonitor.config.DustProperties;
import com.dustmonitor.service.DustMonitorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
public class UdpSensorServer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(UdpSensorServer.class);

    private final DustProperties dustProperties;
    private final DustMonitorService dustMonitorService;
    private final ObjectMapper objectMapper;

    public UdpSensorServer(DustProperties dustProperties,
                           DustMonitorService dustMonitorService,
                           ObjectMapper objectMapper) {
        this.dustProperties = dustProperties;
        this.dustMonitorService = dustMonitorService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) {
        if (!Boolean.TRUE.equals(dustProperties.getUdp().getEnabled())) {
            log.info("UDP sensor server is disabled");
            return;
        }

        int port = dustProperties.getUdp().getPort();
        Thread udpThread = new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(port)) {
                byte[] buffer = new byte[1024];
                log.info("UDP sensor server started on port {}", port);

                while (!Thread.currentThread().isInterrupted()) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    String json = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                    log.debug("UDP received: {}", json);

                    try {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> data = objectMapper.readValue(json, Map.class);
                        String areaId = (String) data.get("areaId");
                        Number concentration = (Number) data.get("concentration");

                        if (areaId != null && concentration != null) {
                            dustMonitorService.ingestSensorData(areaId, concentration.doubleValue());
                        }
                    } catch (Exception e) {
                        log.warn("Failed to parse UDP data: {}", e.getMessage());
                    }
                }
            } catch (Exception e) {
                log.error("UDP server error: {}", e.getMessage());
            }
        }, "udp-sensor-server");
        udpThread.setDaemon(true);
        udpThread.start();
    }
}
