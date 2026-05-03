package chsu.example.sports_medicine.repository;

import chsu.example.sports_medicine.model.Monitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MonitorRepository extends JpaRepository<Monitor, Long> {
    @Query("SELECT m FROM Monitor m WHERE LOWER(m.modelName) LIKE LOWER(CONCAT('%', :filter, '%'))")
    List<Monitor> search(@Param("filter") String filter);

    long countByManufacturerId(Long manufacturerId);
    List<Monitor> findByManufacturerId(Long manufacturerId);

    long countByMatrixTypeId(Long matrixTypeId);
    List<Monitor> findByMatrixTypeId(Long matrixTypeId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Monitor m WHERE m.manufacturer.id = :manufacturerId")
    void deleteByManufacturerId(@Param("manufacturerId") Long manufacturerId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Monitor m WHERE m.matrixType.id = :matrixTypeId")
    void deleteByMatrixTypeId(@Param("matrixTypeId") Long matrixTypeId);
}