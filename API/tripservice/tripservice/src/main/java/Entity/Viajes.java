package Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "viajes", schema = "tripservicedb", indexes = {
        @Index(name = "CHOFER", columnList = "CHOFER"),
        @Index(name = "CLIENTE", columnList = "CLIENTE")
})
public class Viajes {
    @Id
    @Column(name = "IDVIAJE", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFER")
    private Choferes chofer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CLIENTE")
    private Clientes cliente;

    @Column(name = "TIPOVIAJE", length = 15)
    private String tipoviaje;

    @Column(name = "IMPORTE", nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    @ColumnDefault("'SIN ASIGNAR'")
    @Lob
    @Column(name = "ESTADO", nullable = false)
    private String estado;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "FECHAHORAVIAJE", nullable = false)
    private Instant fechahoraviaje;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "FECHAHORAPEDIDOVIAJE", nullable = false)
    private Instant fechahorapedidoviaje;

    @ColumnDefault("0")
    @Column(name = "PAGADO", nullable = false)
    private Boolean pagado = false;

    @Column(name = "MEDIODEPAGO", nullable = false, length = 25)
    private String mediodepago;

}