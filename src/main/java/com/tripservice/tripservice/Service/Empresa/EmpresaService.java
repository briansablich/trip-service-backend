package com.tripservice.tripservice.Service.Empresa;

import com.tripservice.tripservice.Service.Comun.DatosDeFicha;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.EmpresaDto;
import com.tripservice.tripservice.Entity.Empresa;
import com.tripservice.tripservice.Mapper.EmpresaMapper;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class EmpresaService implements IEmpresaService{

    private final VerificadorDeAgencia verificador;

    private final EmpresaRepository empresaRepository;
    private final EmpresaMapper empresaMapper;
    private final DatosDeFicha datosDeFicha;

    @Autowired
    public EmpresaService(EmpresaRepository empresaRepository, EmpresaMapper empresaMapper, DatosDeFicha datosDeFicha, VerificadorDeAgencia verificador) {
        this.verificador = verificador;
        this.empresaRepository = empresaRepository;
        this.empresaMapper = empresaMapper;
        this.datosDeFicha = datosDeFicha;
    }

    @Override
    public Boolean save(EmpresaDto empresaDto) {
        verificador.empresaAEditar(empresaDto.getId());
        try{
            Empresa empresa = empresaMapper.toEntity(empresaDto);
            if (empresa.getDomicilio() != null) {
                // Domicilio según A3 (ver DatosDeFicha)
                Long idDomicilioActual = null;
                if (empresa.getId() != null) {
                    Empresa actual = empresaRepository.findById(empresa.getId()).orElseThrow();
                    idDomicilioActual = actual.getDomicilio() == null ? null : actual.getDomicilio().getId();
                }
                empresa.setDomicilio(datosDeFicha.domicilioPara(idDomicilioActual, empresa.getDomicilio()));
                empresaRepository.save(empresa);
                return true;
            }
            return false;
        }
        catch(Exception e){
            System.err.println(e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean cambiarEstado(Integer id) {
        if(empresaRepository.existsById(id)){
            EmpresaDto empresaDto = empresaMapper.toDto(empresaRepository.findById(id).get());
            empresaDto.setEstado(!empresaDto.getEstado());
            this.save(empresaDto);
            return true;
        } else return false;
    }

    @Override
    public EmpresaDto findById(Integer id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la empresa con el id: " + id));
        return empresaMapper.toDto(empresa);
    }

    @Override
    public Page<EmpresaDto> findPage(Pageable pageable) {
        return empresaRepository.findAllByOrderByIdAsc(pageable).map(empresaMapper::toDto);
    }
}
