package vacaciones_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "BLACKOUT")
public class Blackout {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_blackout;

    // En Blackout.java

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "co_cia", referencedColumnName = "co_cia"),
            @JoinColumn(name = "co_area", referencedColumnName = "co_area")
    })
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Area area;

    private LocalDate fecha_inicio;
    private LocalDate fecha_fin;
    private String motivo;
    private Boolean activo;
}