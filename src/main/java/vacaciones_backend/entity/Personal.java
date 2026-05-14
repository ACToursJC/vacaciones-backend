package vacaciones_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "PERSONAL")
public class Personal {
    @Id
    private String CODIGO;

    private String NOMBRE;
    private String APELLIDO_P;
    private String APELLIDO_M;
    private String E_MAIL;
    private String CARGO;
    private String O_SITUACIO;

    // ASEGÚRATE DE QUE ESTÉ ASÍ PARA QUE getDIAS_VACAC() FUNCIONE
    private Float DIAS_VACAC;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "co_cia", referencedColumnName = "co_cia"),
            @JoinColumn(name = "co_area", referencedColumnName = "co_area")
    })
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Area area;
}