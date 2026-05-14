package vacaciones_backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "AREA")
@IdClass(AreaId.class) // <--- ESTA ES LA CLAVE
public class Area {

    @Id // Marcamos co_cia como parte del ID
    private String co_cia;

    @Id // Marcamos co_area también como parte del ID
    private String co_area;

    private String de_area;

    private String fg_vigente;
}