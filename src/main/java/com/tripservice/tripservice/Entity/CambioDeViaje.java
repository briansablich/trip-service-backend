package com.tripservice.tripservice.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.TenantId;

import java.time.LocalDateTime;

/**
 * Un cambio de un viaje (D40): qué campo, valor de antes y de después, fecha y autor. El
 * alta es un cambio con el campo {@code alta}. No se edita ni se borra.
 */
@Getter
@Setter
@Entity
@Table(name = "cambiosxviaje", schema = "tripservicedb")
public class CambioDeViaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDCAMBIO", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "VIAJE", nullable = false)
    private Viaje viaje;

    /** Hora de Argentina (D31). */
    @Column(name = "FECHA", nullable = false)
    private LocalDateTime fecha;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "AUTOR", nullable = false)
    private Usuario autor;

    @Column(name = "CAMPO", nullable = false, length = 40)
    private String campo;

    @Column(name = "ANTES", length = 500)
    private String antes;

    @Column(name = "DESPUES", length = 500)
    private String despues;

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private Sistema idsistema;
}
