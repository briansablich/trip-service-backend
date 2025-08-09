package com.tripservice.tripservice.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class ChoferxsistemaId implements Serializable {
    private static final long serialVersionUID = -7606986357642358931L;
    @Column(name = "CHOFER", nullable = false)
    private Integer chofer;

    @Column(name = "IDSISTEMA", nullable = false)
    private Short idsistema;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        ChoferxsistemaId entity = (ChoferxsistemaId) o;
        return Objects.equals(this.chofer, entity.chofer) &&
                Objects.equals(this.idsistema, entity.idsistema);
    }

    @Override
    public int hashCode() {
        return Objects.hash(chofer, idsistema);
    }

}