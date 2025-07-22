package Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tipos_vehiculos", schema = "tripservicedb")
public class TiposVehiculos {
    @Id
    @Column(name = "IDTIPO", nullable = false)
    private Short id;

    @Column(name = "TIPO", nullable = false, length = 20)
    private String tipo;

    @Column(name = "CANT_ASIENTOS")
    private Short cantAsientos;

}