package vacaciones_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vacaciones_backend.entity.Personal;

@Repository
public interface PersonalRepository extends JpaRepository<Personal, String> {
    // findById, save, findAll, etc.
}