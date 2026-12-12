package com.tripservice.tripservice.Entity;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class EntidadBase {

    /** No se actualiza: al editar, el pedido no la trae y quedaría nula (V6). */
    @CreatedDate
    @Column(name="FECHAHORACREACION", updatable = false)
    private LocalDateTime fechaHoraCreacion;

    @LastModifiedDate
    @Column(name="FECHAHORAACTUALIZACION")
    private LocalDateTime fechaHoraActualizacion;

}