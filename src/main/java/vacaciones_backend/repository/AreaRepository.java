package vacaciones_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vacaciones_backend.entity.Area;
import vacaciones_backend.entity.AreaId; // Importamos el nuevo ID

@Repository
public interface AreaRepository extends JpaRepository<Area, AreaId> {
    // Ahora el ID no es String, es AreaId
}