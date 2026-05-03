package chsu.example.sports_medicine.repository;

import chsu.example.sports_medicine.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    long countByMonitorId(Long monitorId);
    void deleteByMonitorId(Long monitorId);
}