package com.tripservice.tripservice.Service.Empresa;

import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Dto.EmpresaDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IEmpresaService {
    Boolean save (EmpresaDto empresaDto);
    Boolean cambiarEstado (Integer id);
    EmpresaDto findById (Integer id);
    Page<EmpresaDto> findPage (Pageable pageable);
}
