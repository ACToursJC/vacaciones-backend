package vacaciones_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vacaciones_backend.entity.Blackout;
import java.time.LocalDate;
import java.util.List;

public interface BlackoutRepository extends JpaRepository<Blackout, Integer> {
    @Query("SELECT b FROM Blackout b WHERE b.area.co_cia = ?1 AND b.area.co_area = ?2 AND b.activo = true " +
            "AND (b.fecha_inicio <= ?4 AND b.fecha_fin >= ?3)")
    List<Blackout> findOverlappingBlackouts(String cia, String area, LocalDate inicio, LocalDate fin);

    @Query("SELECT b FROM Blackout b WHERE b.area.co_cia = ?1 AND b.area.co_area = ?2")
    List<Blackout> findByArea(String cia, String area);
}