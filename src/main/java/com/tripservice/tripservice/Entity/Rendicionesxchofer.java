package com.tripservice.tripservice.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.annotation.CreatedDate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "rendicionesxchofer", schema = "tripservicedb", indexes = {
        @Index(name = "CHOFER", columnList = "CHOFER")
})
public class Rendicionesxchofer extends EntidadBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDRENDICION", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CHOFER", nullable = false)
    private Chofer chofer;

//    @CreatedDate
//    @Column(name = "FECHARENDICION", nullable = false)
//    private Instant fecharendicion;

    /** Lo calcula el sistema (D8): positivo, la agencia le paga al chofer; negativo, al revés. */
    @Column(name = "TOTALRENDIDO", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalrendido;

    @Column(name = "OBSERVACIONES", length = 150)
    private String observaciones;

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

    /** Quién la hizo (P4). Las anteriores a V10 no lo tienen. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AUTOR")
    private Usuario autor;

    /** Cómo se liquidó; puede faltar (por ejemplo, si el total es 0). */
    @Enumerated(EnumType.STRING)
    @Column(name = "FORMADEPAGO")
    private FormaDePago formaDePago;

    public enum FormaDePago {
        EFECTIVO,
        TRANSFERENCIA
    }

    /** Una rendición no se edita: se anula (D38). */
    public enum Estado {
        VIGENTE,
        ANULADA
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", nullable = false)
    private Estado estado = Estado.VIGENTE;

    @Column(name = "FECHAANULACION")
    private LocalDateTime fechaAnulacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AUTORANULACION")
    private Usuario autorAnulacion;

    @Column(name = "MOTIVOANULACION", length = 200)
    private String motivoAnulacion;

    /** Los movimientos manuales que incluyó (D38). */
    @JsonIgnore
    @OneToMany(mappedBy = "rendicion")
    private Set<Movimiento> movimientos = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idrendicion")
    private Set<Rendicionxviaje> rendicionxviajes = new LinkedHashSet<>();

}