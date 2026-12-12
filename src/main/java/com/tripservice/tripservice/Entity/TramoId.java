package com.tripservice.tripservice.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

/** Un tramo se identifica por su viaje y su orden (D34). */
@Getter
@Setter
@Embeddable
public class TramoId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "VIAJE", nullable = false)
    private Long viaje;

    @Column(name = "ORDEN", nullable = false)
    private Short orden;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        TramoId otro = (TramoId) o;
        return Objects.equals(viaje, otro.viaje) && Objects.equals(orden, otro.orden);
    }

    @Override
    public int hashCode() {
        return Objects.hash(viaje, orden);
    }
}
