package vacaciones_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmpleadoResumenDTO {
    private String codigo;
    private String nombreCompleto;
    private String area;
    private Double diasAprobados;
    private Double diasDisponibles;
    private Long cantidadPendientes;
}