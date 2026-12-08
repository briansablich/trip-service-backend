package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Cliente}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClienteDto implements Serializable {
    private Integer id;
    private PersonaDto persona;
    private EmpresaResumenDto empresa;
    private String observaciones;
    private Boolean estado = false;
    private SistemaDto idsistema;
    private DomicilioDto domicilio;
    private String telefono;
    private String email;
}