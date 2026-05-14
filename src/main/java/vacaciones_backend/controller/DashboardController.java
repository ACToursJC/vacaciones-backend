package vacaciones_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vacaciones_backend.dto.DashboardDTO;
import vacaciones_backend.service.VacacionService;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired private VacacionService vacacionService;

    @GetMapping("/{codigo}")
    public DashboardDTO getDashboard(@PathVariable String codigo) {
        return vacacionService.obtenerResumenDashboard(codigo);
    }
}