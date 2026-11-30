package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Usuario}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsuarioDto implements Serializable {
    private Integer id;
    private String email;
    private String contrasenia;
    private ChoferDto chofer;
    private RolDto rol;
    private SistemaDto idsistema;
}