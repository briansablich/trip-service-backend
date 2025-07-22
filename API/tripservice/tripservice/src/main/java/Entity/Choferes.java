package Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "choferes", schema = "tripservicedb", indexes = {
        @Index(name = "PERSONA", columnList = "PERSONA"),
        @Index(name = "VEHICULO", columnList = "VEHICULO")
})
public class Choferes {
    @Id
    @Column(name = "IDCHOFER", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PERSONA", nullable = false)
    private Personas persona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VEHICULO")
    private Vehiculos vehiculo;

    @Column(name = "OBSERVACIONES", length = 150)
    private String observaciones;

    @ColumnDefault("1")
    @Column(name = "ESTADO", nullable = false)
    private Boolean estado = false;

}