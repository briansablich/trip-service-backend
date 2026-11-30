package com.tripservice.tripservice.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;
import org.hibernate.annotations.ColumnDefault;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class DomiciliosxviajeId implements Serializable {
    private static final long serialVersionUID = 4737233821724657266L;
    @Column(name = "VIAJE", nullable = false)
    private Long viaje;

    @ColumnDefault("1")
    @Column(name = "ORDEN", nullable = false)
    private Short orden;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        DomiciliosxviajeId entity = (DomiciliosxviajeId) o;
        return Objects.equals(this.viaje, entity.viaje) &&
                Objects.equals(this.orden, entity.orden);
    }

    @Override
    public int hashCode() {
        return Objects.hash(viaje, orden);
    }

}