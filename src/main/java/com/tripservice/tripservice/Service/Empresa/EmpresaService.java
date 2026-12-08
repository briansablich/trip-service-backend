package com.tripservice.tripservice.Service.Empresa;

import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.EmpresaDto;
import com.tripservice.tripservice.Entity.Domicilio;
import com.tripservice.tripservice.Entity.Empresa;
import com.tripservice.tripservice.Mapper.EmpresaMapper;
import com.tripservice.tripservice.Repository.DomicilioRepository;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class EmpresaService implements IEmpresaService{

    private final VerificadorDeAgencia verificador;

    private final EmpresaRepository empresaRepository;
    private final EmpresaMapper empresaMapper;
    private final DomicilioRepository domicilioRepository;

    @Autowired
    public EmpresaService(EmpresaRepository empresaRepository, EmpresaMapper empresaMapper, DomicilioRepository domicilioRepository, VerificadorDeAgencia verificador) {
        this.verificador = verificador;
        this.empresaRepository = empresaRepository;
        this.empresaMapper = empresaMapper;
        this.domicilioRepository = domicilioRepository;
    }

    @Override
    public Boolean save(EmpresaDto empresaDto) {
        verificador.empresaAEditar(empresaDto.getId());
        try{
            Empresa empresa = empresaMapper.toEntity(empresaDto);
            if (empresa.getDomicilio() != null) {
                Domicilio domicilio = empresa.getDomicilio();

                Optional<Domicilio> domExistente = domicilioRepository.findByDireccionAndLocalidadAndProvinciaId(
                        domicilio.getDireccion(),
                        domicilio.getLocalidad(),
                        domicilio.getProvincia().getId()
                );

                if (domExistente.isPresent()) {
                    // IMPORTANTE: Si existe, reemplazamos el objeto entero por el de la BD
                    empresa.setDomicilio(domExistente.get());
                } else {
                    // Si no existe, nos aseguramos de que el ID sea null antes de guardar
                    domicilio.setId(null);
                    domicilioRepository.save(domicilio);
                }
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
    public List<EmpresaDto> findAll() {
        return empresaRepository.findAll()
                .stream()
                .map(empresaMapper::toDto)
                .toList();
    }
}
