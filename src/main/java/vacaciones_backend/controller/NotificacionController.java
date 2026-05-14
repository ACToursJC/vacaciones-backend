package vacaciones_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vacaciones_backend.entity.Notificacion;
import vacaciones_backend.repository.NotificacionRepository;
import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
@CrossOrigin(origins = "*")
public class NotificacionController {

    @Autowired private NotificacionRepository notiRepo;

    @GetMapping("/{codigo}")
    public List<Notificacion> getNotificaciones(@PathVariable String codigo) {
        return notiRepo.findByPersonal_CODIGOAndLeidoFalse(codigo);
    }

    @PostMapping("/leer/{id}")
    public void marcarLeida(@PathVariable Integer id) {
        Notificacion n = notiRepo.findById(id).orElseThrow();
        n.setLeido(true);
        notiRepo.save(n);
    }

    @PostMapping("/notificaciones/leer-todas/{codigo}")
    public void marcarTodasLeidas(@PathVariable String codigo) {
        List<Notificacion> notas = notiRepo.findByPersonal_CODIGOAndLeidoFalse(codigo);
        notas.forEach(n -> n.setLeido(true));
        notiRepo.saveAll(notas);
    }
}