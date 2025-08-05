package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Domicilio}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DomicilioDto implements Serializable {
    private Long id;
    private String direccion;
    private String localidad;
    private ProvinciaDto provincia;
    private String ubicacion;
    private String observaciones;
    private SistemaDto idsistema;
}