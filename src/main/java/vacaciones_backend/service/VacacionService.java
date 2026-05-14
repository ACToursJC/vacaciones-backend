package vacaciones_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vacaciones_backend.entity.*;
import vacaciones_backend.repository.*;
import vacaciones_backend.dto.DashboardDTO;


import java.time.LocalDate;
import java.util.List;

@Service
public class VacacionService {

    @Autowired private VacacionRepository vacacionRepo;
    @Autowired private BlackoutRepository blackoutRepo;
    @Autowired private NotificacionRepository notiRepo;
    @Autowired private PersonalRepository personalRepo;
    @Autowired private AreaRepository areaRepo;
    @Autowired private UsuarioRepository usuarioRepository;

    // 1. INYECTAR EL SERVICIO DE NOTIFICACIÓN PUSH
    @Autowired private NotificationService pushService;

    public String solicitarVacacion(Vacacion solicitud) {
        Personal empleadoCompleto = personalRepo.findById(solicitud.getPersonal().getCODIGO())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        solicitud.setPersonal(empleadoCompleto);
        Area area = empleadoCompleto.getArea();

        List<Blackout> blackouts = blackoutRepo.findOverlappingBlackouts(
                area.getCo_cia(), area.getCo_area(),
                solicitud.getFecha_inicio(), solicitud.getFecha_fin()
        );

        if (!blackouts.isEmpty()) {
            return "BLOQUEO: Las fechas coinciden con un periodo de Blackout: " + blackouts.get(0).getMotivo();
        }

        long cruces = vacacionRepo.countApprovedInDates(
                area.getCo_cia(), area.getCo_area(),
                solicitud.getFecha_inicio(), solicitud.getFecha_fin()
        );

        if (cruces >= 2) {
            return "ÁREA LLENA: Ya hay " + cruces + " personas de su área en esas fechas. Intente otra fecha.";
        }

        solicitud.setEstado("PENDIENTE");
        vacacionRepo.save(solicitud);

        // 2. NUEVO: Crear una notificación real para TODOS los administradores
        // Buscamos a los usuarios con rol ADMIN
        List<Usuario> admins = usuarioRepository.findByRol("ADMIN");
        for (Usuario admin : admins) {
            Notificacion n = new Notificacion();
            n.setPersonal(admin.getPersonal()); // La notificación es para el admin
            n.setTitulo("Nueva Solicitud");
            // Guardamos el código del empleado en el mensaje o un campo nuevo para el link
            n.setMensaje(solicitud.getPersonal().getCODIGO() + ":" + solicitud.getPersonal().getNOMBRE() + " ha solicitado vacaciones.");
            n.setLeido(false);
            notiRepo.save(n);
        }

        pushService.notifyAdmins("NUEVA_SOLICITUD");
        return "OK";
    }

    public void responderSolicitud(Integer id, String estado, String adminUser, String obs) {
        Vacacion v = vacacionRepo.findById(id).orElseThrow();
        v.setEstado(estado);
        v.setAprobado_por(adminUser);
        v.setObservacion(obs);
        vacacionRepo.save(v);

        Notificacion n = new Notificacion();
        n.setPersonal(v.getPersonal());
        n.setTitulo("Solicitud de Vacaciones " + estado);
        n.setMensaje("Tu solicitud del " + v.getFecha_inicio() + " ha sido " + estado + ". Observación: " + obs);
        notiRepo.save(n);

        // 3. DISPARAR NOTIFICACIÓN AL EMPLEADO ESPECÍFICO (Para que se entere del cambio)
        pushService.notifyUser(v.getPersonal().getCODIGO(), "SOLICITUD_PROCESADA");
    }

    public DashboardDTO obtenerResumenDashboard(String codigo) {
        Personal p = personalRepo.findById(codigo).orElseThrow();
        DashboardDTO dto = new DashboardDTO();
        dto.setNombreEmpleado(p.getNOMBRE() + " " + p.getAPELLIDO_P());
        dto.setAreaNombre(p.getArea().getDe_area());
        Float diasGanados = p.getDIAS_VACAC() != null ? p.getDIAS_VACAC() : 0f;

        List<Vacacion> listaVacaciones = vacacionRepo.findByPersonal_CODIGO(codigo);
        double diasUsados = listaVacaciones.stream()
                .filter(v -> "APROBADO".equals(v.getEstado()))
                .mapToDouble(Vacacion::getDias)
                .sum();

        dto.setDiasDisponibles(diasGanados - (float)diasUsados);
        dto.setBlackoutsArea(blackoutRepo.findByArea(p.getArea().getCo_cia(), p.getArea().getCo_area()));
        return dto;
    }

    public void eliminarSolicitud(Integer id) {
        Vacacion v = vacacionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        if ("PENDIENTE".equals(v.getEstado())) {
            String codigoEmpleado = v.getPersonal().getCODIGO();
            vacacionRepo.delete(v);

            // 4. AVISAR A ADMINS QUE UNA SOLICITUD PENDIENTE FUE BORRADA
            pushService.notifyAdmins("SOLICITUD_ELIMINADA");
        } else {
            throw new RuntimeException("No se puede eliminar una solicitud ya procesada");
        }
    }
}