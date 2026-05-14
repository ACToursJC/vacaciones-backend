package vacaciones_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "NOTIFICACIONES")
public class Notificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_notificacion;

    @ManyToOne
    @JoinColumn(name = "codigo_personal")
    private Personal personal;

    private String titulo;
    private String mensaje;
    private Boolean leido = false;
    private LocalDateTime fecha = LocalDateTime.now();
}