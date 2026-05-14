package vacaciones_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vacaciones_backend.dto.LoginResponse;
import vacaciones_backend.entity.Usuario;
import vacaciones_backend.service.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        String token = authService.authenticate(username, password);
        Usuario user = authService.getUsuarioData(username);

        return new LoginResponse(
                token,
                user.getUsername(),
                user.getRol(),
                user.getPersonal().getArea().getCo_area(),
                user.getPersonal().getCODIGO()
        );
    }
}