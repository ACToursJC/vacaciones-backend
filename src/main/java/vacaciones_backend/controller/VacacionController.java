package vacaciones_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vacaciones_backend.entity.Vacacion;
import vacaciones_backend.service.VacacionService;
import vacaciones_backend.repository.VacacionRepository;
import java.util.List;

@RestController
@RequestMapping("/api/vacaciones")
@CrossOrigin(origins = "*")
public class VacacionController {

    @Autowired private VacacionService vacacionService;
    @Autowired private VacacionRepository vacacionRepo;

    // SOLICITUDES DEL USUARIO
    @GetMapping("/mis-vacaciones/{codigo}")
    public List<Vacacion> misVacaciones(@PathVariable String codigo) {
        return vacacionRepo.findByPersonal_CODIGO(codigo);
    }

    // CALENDARIO PARA TODOS LOS USUARIOS
    @GetMapping("/calendario-area")
    public List<Vacacion> calendarioArea(@RequestParam String cia,
                                         @RequestParam String area,
                                         @RequestParam String areaUsuarioLogueado) {
        // Solo Administración (05) ve todas las áreas
        if (!areaUsuarioLogueado.equals("05") && !areaUsuarioLogueado.equals(area)) {
            throw new RuntimeException("No tiene permiso para ver esta área");
        }
        return vacacionRepo.findByArea(cia, area);
    }

    @DeleteMapping("/eliminar/{id}")
    public void eliminar(@PathVariable Integer id) {
        vacacionService.eliminarSolicitud(id);
    }

    @PostMapping("/solicitar")
    public String solicitar(@RequestBody Vacacion solicitud) {
        return vacacionService.solicitarVacacion(solicitud);
    }
}