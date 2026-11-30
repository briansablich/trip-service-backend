package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Empresa}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmpresaDto implements Serializable {
    private Integer id;
    private String nombre;
    private DomicilioDto domicilio;
    private String cuit;
    private String email;
    private String observaciones;
    private Boolean estado = false;
    private SistemaDto idsistema;
}