package vacaciones_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String home() {
        return "Backend Vacaciones OK 🚀";
    }

    // Pruebas generar hash Bcrypt
    @GetMapping("/generar-hash")
    public String generarHash(@RequestParam String password) {
        return "Para la clave [" + password + "] el hash es: " + passwordEncoder.encode(password);
    }
}