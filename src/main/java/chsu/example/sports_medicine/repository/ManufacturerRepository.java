package chsu.example.sports_medicine.repository;

import chsu.example.sports_medicine.model.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {
    @Query("SELECT m FROM Manufacturer m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :filter, '%')) OR LOWER(m.country) LIKE LOWER(CONCAT('%', :filter, '%'))")
    List<Manufacturer> search(@Param("filter") String filter);
}