package com.tripservice.tripservice.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

/** Un viaje se rinde una vez por cada chofer que tiene un tramo (D36, P5), en una sola rendición vigente (D38). */
@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class RendicionxviajeId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "VIAJE", nullable = false)
    private Long viaje;

    @Column(name = "CHOFER", nullable = false)
    private Integer chofer;

    /** Con las anuladas, un viaje puede estar en varias rendiciones del chofer (D38). */
    @Column(name = "IDRENDICION", nullable = false)
    private Long rendicion;

    public RendicionxviajeId(Long viaje, Integer chofer, Long rendicion) {
        this.viaje = viaje;
        this.chofer = chofer;
        this.rendicion = rendicion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        RendicionxviajeId otro = (RendicionxviajeId) o;
        return Objects.equals(viaje, otro.viaje) && Objects.equals(chofer, otro.chofer)
                && Objects.equals(rendicion, otro.rendicion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(viaje, chofer, rendicion);
    }
}
