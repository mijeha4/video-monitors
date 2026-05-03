package chsu.example.sports_medicine.repository;

import chsu.example.sports_medicine.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    long countByMonitorId(Long monitorId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Warehouse w WHERE w.monitor.id = :monitorId")
    void deleteByMonitorId(@Param("monitorId") Long monitorId);

    @Query("SELECT w FROM Warehouse w LEFT JOIN w.monitor m WHERE LOWER(m.modelName) LIKE LOWER(CONCAT('%', :filter, '%'))")
    List<Warehouse> search(@Param("filter") String filter);
}