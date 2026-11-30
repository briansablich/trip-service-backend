package com.tripservice.tripservice.Service.Empresa;

import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Dto.EmpresaDto;

import java.util.List;

public interface IEmpresaService {
    Boolean save (EmpresaDto empresaDto);
    Boolean cambiarEstado (Integer id);
    EmpresaDto findById (Integer id);
    List<EmpresaDto> findAll ();
}
