package vacaciones_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "VACACIONES")
public class Vacacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_vacacion;

    @ManyToOne
    @JoinColumn(name = "codigo_personal")
    private Personal personal;

    private LocalDate fecha_inicio;
    private LocalDate fecha_fin;
    private Integer dias;
    private String estado;
    private LocalDateTime fecha_solicitud = LocalDateTime.now();
    private LocalDateTime fecha_aprobacion;
    private String aprobado_por;
    private String observacion;
}