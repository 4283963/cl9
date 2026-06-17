package com.dustmonitor.repository;

import com.dustmonitor.model.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    List<SensorData> findTop3ByAreaIdOrderByTimestampDesc(String areaId);

    List<SensorData> findByAreaIdAndTimestampAfterOrderByTimestampDesc(String areaId, LocalDateTime after);

    void deleteByTimestampBefore(LocalDateTime cutoff);
}
