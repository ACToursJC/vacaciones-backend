package vacaciones_backend.dto;

import lombok.Data;
import vacaciones_backend.entity.Blackout;
import java.util.List;

@Data
public class DashboardDTO {
    private String nombreEmpleado;
    private String areaNombre;
    private Float diasDisponibles;
    private List<Blackout> blackoutsArea;
}