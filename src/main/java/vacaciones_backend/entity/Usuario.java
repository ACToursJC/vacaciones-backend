package vacaciones_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "USUARIOS")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_usuario;
    private String username;
    private String password_hash;
    private String rol;
    private Boolean activo;

    // Relación con la tabla Personal
    @OneToOne
    @JoinColumn(name = "codigo_personal", referencedColumnName = "CODIGO")
    private Personal personal;

    private LocalDateTime fecha_creacion;
}