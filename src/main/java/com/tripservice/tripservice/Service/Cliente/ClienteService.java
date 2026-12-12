package com.tripservice.tripservice.Service.Cliente;

import com.tripservice.tripservice.Service.Comun.DatosDeFicha;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Entity.*;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Mapper.ClienteMapper;
import com.tripservice.tripservice.Repository.ClienteRepository;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class ClienteService implements IClienteService {

    private final VerificadorDeAgencia verificador;

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final EmpresaRepository empresaRepository;
    private final DatosDeFicha datosDeFicha;


    @Autowired
    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper,
                          EmpresaRepository empresaRepository, DatosDeFicha datosDeFicha, VerificadorDeAgencia verificador) {
        this.verificador = verificador;
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.empresaRepository = empresaRepository;
        this.datosDeFicha = datosDeFicha;
    }

    //repensar toda esta lógica, debe complejizarse mas
    @Override
    @Transactional
    public Boolean save(ClienteDto clienteDto) {
        verificador.clienteAEditar(clienteDto.getId());
        if (clienteDto.getEmpresa() != null) {
            verificador.empresa(clienteDto.getEmpresa().id());
        }
        if (clienteDto.getId() != null && clienteDto.getPersona() != null) {
            Cliente actual = clienteRepository.findById(clienteDto.getId()).orElseThrow();
            datosDeFicha.verificarDniParaEdicion(
                    actual.getPersona() == null ? null : actual.getPersona().getId(), clienteDto.getPersona().getDni());
        }
        try {
            // 1. Mapear DTO a Entidad
            Cliente cliente = clienteMapper.toEntity(clienteDto);

            // Persona y domicilio según A3 (ver DatosDeFicha)
            if (cliente.getId() == null) {
                cliente.setPersona(datosDeFicha.personaParaAlta(cliente.getPersona()));
                cliente.setDomicilio(datosDeFicha.domicilioPara(null, cliente.getDomicilio()));
            } else {
                Cliente actual = clienteRepository.findById(cliente.getId()).orElseThrow();
                cliente.setPersona(datosDeFicha.personaParaEdicion(
                        actual.getPersona() == null ? null : actual.getPersona().getId(), cliente.getPersona()));
                cliente.setDomicilio(datosDeFicha.domicilioPara(
                        actual.getDomicilio() == null ? null : actual.getDomicilio().getId(), cliente.getDomicilio()));
            }

            // Con persona y domicilio ya guardados, se guarda la ficha
            clienteRepository.save(cliente);
            return true;

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }


    @Override
    public List<ClienteDto> findAllByEmpresa(Integer idEmpresa) {
        if(!empresaRepository.existsById(idEmpresa)){
            throw new ResourceNotFoundException("No existe la empresa con id: " + idEmpresa);
        } else {
            Empresa empresa = empresaRepository.getReferenceById(idEmpresa);
            return clienteRepository.findAllByEmpresa(empresa)
                    .stream()
                    .map(clienteMapper::toDto)
                    .toList();
        }
    }

    @Override
    public Boolean cambiarEstado(int id) {
        if(clienteRepository.existsById(id)){
            ClienteDto clienteDto = clienteMapper.toDto(clienteRepository.findById(id).get());
            clienteDto.setEstado(!clienteDto.getEstado());
            this.save(clienteDto);
            return true;
        } else return false;
    }

    @Override
    public ClienteDto findById(int id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el cliente con el id: " + id));
        return clienteMapper.toDto(cliente);
    }
}
