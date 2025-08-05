package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Imagenxvehiculo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Vehiculo}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehiculoDto implements Serializable {
    private Integer id;
    private TiposVehiculoDto tipo;
    private Integer modelo;
    private String patente;
    private Boolean taxi = false;
    private Boolean estado = false;
    private String nombremodelo;
    private String marca;
    private Set<Chofer> choferes = new LinkedHashSet<>();
    private Set<Imagenxvehiculo> imagenxvehiculos = new LinkedHashSet<>();
}