package vacaciones_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vacaciones_backend.entity.Vacacion;
import java.time.LocalDate;
import java.util.List;

public interface VacacionRepository extends JpaRepository<Vacacion, Integer> {
    @Query("SELECT COUNT(v) FROM Vacacion v WHERE v.personal.area.co_cia = ?1 AND v.personal.area.co_area = ?2 " +
            "AND v.estado = 'APROBADO' AND (v.fecha_inicio <= ?4 AND v.fecha_fin >= ?3)")
    long countApprovedInDates(String cia, String area, LocalDate inicio, LocalDate fin);

    List<Vacacion> findByPersonal_CODIGO(String codigo);

    @Query("SELECT v FROM Vacacion v WHERE v.personal.area.co_cia = ?1 AND v.personal.area.co_area = ?2")
    List<Vacacion> findByArea(String cia, String area);
}