package com.dustmonitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "sensor")
public class SensorAreaConfig {

    private List<AreaInfo> areas = new ArrayList<>();

    public List<AreaInfo> getAreas() { return areas; }
    public void setAreas(List<AreaInfo> areas) { this.areas = areas; }

    public static class AreaInfo {
        private String id;
        private String name;
        private Integer row;
        private Integer col;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Integer getRow() { return row; }
        public void setRow(Integer row) { this.row = row; }
        public Integer getCol() { return col; }
        public void setCol(Integer col) { this.col = col; }
    }
}
