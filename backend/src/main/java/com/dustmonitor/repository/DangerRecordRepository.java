package com.dustmonitor.repository;

import com.dustmonitor.model.DangerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DangerRecordRepository extends JpaRepository<DangerRecord, Long> {

    List<DangerRecord> findByAreaIdOrderByTriggeredAtDesc(String areaId);

    List<DangerRecord> findByTriggeredAtBetweenOrderByTriggeredAtDesc(LocalDateTime start, LocalDateTime end);

    List<DangerRecord> findAllByOrderByTriggeredAtDesc();
}
