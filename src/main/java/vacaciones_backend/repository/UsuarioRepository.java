package vacaciones_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vacaciones_backend.entity.Usuario;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    // Metodo para el login
    Optional<Usuario> findByUsername(String username);
    List<Usuario> findByRol(String rol);
}