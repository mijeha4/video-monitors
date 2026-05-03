package chsu.example.sports_medicine.repository;

import chsu.example.sports_medicine.model.MatrixType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MatrixTypeRepository extends JpaRepository<MatrixType, Long> {
    @Query("SELECT m FROM MatrixType m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :filter, '%')) OR LOWER(m.description) LIKE LOWER(CONCAT('%', :filter, '%'))")
    List<MatrixType> search(@Param("filter") String filter);
}