package vacaciones_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity; // <--- IMPORTANTE
import org.springframework.web.bind.annotation.*;
import vacaciones_backend.entity.*;
import vacaciones_backend.repository.*;
import vacaciones_backend.service.VacacionService;
import vacaciones_backend.dto.EmpleadoResumenDTO;
import vacaciones_backend.dto.BlackoutDTO;
import vacaciones_backend.entity.Notificacion;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    @Autowired private BlackoutRepository blackoutRepo;
    @Autowired private VacacionRepository vacacionRepo;
    @Autowired private VacacionService vacacionService;
    @Autowired private AreaRepository areaRepo;
    @Autowired private PersonalRepository personalRepo;
    @Autowired private NotificacionRepository notiRepo;

    // 1. Listar personal para el modal de asignar días
    @GetMapping("/personal-vacaciones")
    public List<Personal> listarPersonalVacaciones() {
        return personalRepo.findAll();
    }

    // 2. Endpoint para agregar días de vacaciones
    @PostMapping("/agregar-dias")
    public ResponseEntity<?> agregarDias(@RequestParam String codigo, @RequestParam Float diasAAgregar) {
        Personal p = personalRepo.findById(codigo)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        float actual = p.getDIAS_VACAC() != null ? p.getDIAS_VACAC() : 0f;

        // Validación de tope de 30 días
        if (actual + diasAAgregar > 30) {
            return ResponseEntity.badRequest().body("La suma no puede exceder los 30 días totales");
        }

        p.setDIAS_VACAC(actual + diasAAgregar);
        personalRepo.save(p);

        return ResponseEntity.ok().build();
    }

    // --- TUS OTROS MÉTODOS ---

    @PostMapping("/notificaciones/leer-todas/{codigo}")
    public ResponseEntity<?> marcarTodasLeidas(@PathVariable String codigo) {
        // Buscamos todas las notificaciones no leídas de ese usuario
        List<Notificacion> notas = notiRepo.findByPersonal_CODIGOAndLeidoFalse(codigo);
        notas.forEach(n -> n.setLeido(true));
        notiRepo.saveAll(notas);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/blackouts")
    public List<Blackout> listarTodos() {
        return blackoutRepo.findAll();
    }

    @GetMapping("/areas")
    public List<Area> listarAreas() {
        return areaRepo.findAll();
    }

    @PostMapping("/blackout")
    public Blackout crearBlackout(@RequestBody Map<String, Object> payload) {
        Blackout b = new Blackout();
        Map<String, String> areaData = (Map<String, String>) payload.get("area");
        Area area = areaRepo.findById(new AreaId(areaData.get("co_cia"), areaData.get("co_area")))
                .orElseThrow(() -> new RuntimeException("Área no encontrada"));

        b.setArea(area);
        b.setFecha_inicio(LocalDate.parse(payload.get("fecha_inicio").toString()));
        b.setFecha_fin(LocalDate.parse(payload.get("fecha_fin").toString()));
        b.setMotivo(payload.get("motivo").toString());
        b.setActivo(true);
        return blackoutRepo.save(b);
    }

    @DeleteMapping("/blackout/{id}")
    public void eliminarBlackout(@PathVariable Integer id) {
        blackoutRepo.deleteById(id);
    }

    @GetMapping("/solicitudes-pendientes")
    public List<Vacacion> listarPendientes() {
        return vacacionRepo.findAll().stream()
                .filter(v -> "PENDIENTE".equals(v.getEstado()))
                .collect(Collectors.toList());
    }

    @PostMapping("/procesar-solicitud")
    public void procesar(@RequestParam Integer id,
                         @RequestParam String estado,
                         @RequestParam String adminUser,
                         @RequestParam String observacion) {
        vacacionService.responderSolicitud(id, estado, adminUser, observacion);
    }

    @GetMapping("/resumen-solicitudes")
    public List<EmpleadoResumenDTO> getResumenSolicitudes() {
        return personalRepo.findAll().stream().map(p -> {
            // Sumar días aprobados
            double aprobados = vacacionRepo.findByPersonal_CODIGO(p.getCODIGO()).stream()
                    .filter(v -> "APROBADO".equals(v.getEstado()))
                    .mapToDouble(v -> v.getDias())
                    .sum();

            // Contar pendientes
            long pendientes = vacacionRepo.findByPersonal_CODIGO(p.getCODIGO()).stream()
                    .filter(v -> "PENDIENTE".equals(v.getEstado()))
                    .count();

            float totalGanados = p.getDIAS_VACAC() != null ? p.getDIAS_VACAC() : 0f;

            return new EmpleadoResumenDTO(
                    p.getCODIGO(),
                    p.getNOMBRE() + " " + p.getAPELLIDO_P() + " " + p.getAPELLIDO_M(),
                    p.getArea() != null ? p.getArea().getDe_area() : "SIN ÁREA",
                    aprobados,
                    (double) (totalGanados - aprobados),
                    pendientes
            );
        }).collect(Collectors.toList());
    }

    @GetMapping("/actividad-personal")
    public List<Vacacion> listarActividadPersonal() {
        // Retornamos todas las vacaciones con sus relaciones cargadas
        return vacacionRepo.findAll();
    }
}