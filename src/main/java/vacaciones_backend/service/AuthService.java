package vacaciones_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vacaciones_backend.entity.Usuario;
import vacaciones_backend.repository.UsuarioRepository;
import vacaciones_backend.util.JwtUtil;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public String authenticate(String username, String password) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Comparamos el password enviado con el hash de la base
        if (passwordEncoder.matches(password, usuario.getPassword_hash())) {
            // Si es correcto, generamos el token incluyendo el AREA y el ROL
            return jwtUtil.generateToken(
                    usuario.getUsername(),
                    usuario.getRol(),
                    usuario.getPersonal().getArea().getCo_area(), // <-- Aquí sacamos el área
                    usuario.getPersonal().getCODIGO()
            );
        } else {
            throw new RuntimeException("Contraseña incorrecta");
        }
    }

    public Usuario getUsuarioData(String username) {
        return usuarioRepository.findByUsername(username).orElse(null);
    }
}