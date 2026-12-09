package com.civictrack.repository;

import com.civictrack.domain.Asset;
import com.civictrack.domain.MaintenanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {
    List<MaintenanceRecord> findByAssetOrderByMaintenanceDateDesc(Asset asset);
    long countByAsset(Asset asset);
}
