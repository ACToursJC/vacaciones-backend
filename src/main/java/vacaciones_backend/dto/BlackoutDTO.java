package vacaciones_backend.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BlackoutDTO {
    private String co_cia;
    private String co_area;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String motivo;
}