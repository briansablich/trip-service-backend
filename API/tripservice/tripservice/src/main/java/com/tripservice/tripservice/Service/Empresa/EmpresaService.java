package com.tripservice.tripservice.Service.Empresa;

import com.tripservice.tripservice.Dto.EmpresaDto;
import com.tripservice.tripservice.Entity.Empresa;
import com.tripservice.tripservice.Mapper.EmpresaMapper;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmpresaService implements IEmpresaService{

    private final EmpresaRepository empresaRepository;
    private final EmpresaMapper empresaMapper;

    @Autowired
    public EmpresaService(EmpresaRepository empresaRepository, EmpresaMapper empresaMapper) {
        this.empresaRepository = empresaRepository;
        this.empresaMapper = empresaMapper;
    }

    @Override
    public Boolean save(EmpresaDto empresaDto) {
        try{
            empresaRepository.save(empresaMapper.toEntity(empresaDto));
            return true;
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
    public List<EmpresaDto> findAll() {
        return empresaRepository.findAll()
                .stream()
                .map(empresaMapper::toDto)
                .toList();
    }
}
