package chsu.example.sports_medicine.repository;

import chsu.example.sports_medicine.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    @Query("SELECT r FROM Review r WHERE LOWER(r.comment) LIKE LOWER(CONCAT('%', :filter, '%'))")
    List<Review> search(@Param("filter") String filter);

    long countByMonitorId(Long monitorId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Review r WHERE r.monitor.id = :monitorId")
    void deleteByMonitorId(@Param("monitorId") Long monitorId);
}