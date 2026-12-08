package com.tripservice.tripservice.Service.Cliente;

import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Entity.*;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Mapper.ClienteMapper;
import com.tripservice.tripservice.Repository.ClienteRepository;
import com.tripservice.tripservice.Repository.DomicilioRepository;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import com.tripservice.tripservice.Repository.PersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
class ClienteService implements IClienteService {

    private final VerificadorDeAgencia verificador;

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final EmpresaRepository empresaRepository;
    private final PersonaRepository personaRepository;
    private final DomicilioRepository domicilioRepository;


    @Autowired
    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper,
                          EmpresaRepository empresaRepository, PersonaRepository personaRepository, DomicilioRepository domicilioRepository, VerificadorDeAgencia verificador) {
        this.verificador = verificador;
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.empresaRepository = empresaRepository;
        this.personaRepository = personaRepository;
        this.domicilioRepository = domicilioRepository;
    }

    //repensar toda esta lógica, debe complejizarse mas
    @Override
    public Boolean save(ClienteDto clienteDto) {
        verificador.clienteAEditar(clienteDto.getId());
        if (clienteDto.getEmpresa() != null) {
            verificador.empresa(clienteDto.getEmpresa().getId());
        }
        try {
            // 1. Mapear DTO a Entidad
            Cliente cliente = clienteMapper.toEntity(clienteDto);

            // 2. Manejar la Persona (Ya lo tenemos)
            Persona persona = cliente.getPersona();
            Optional<Persona> personaExistente = personaRepository.findByDni(persona.getDni());
            if (personaExistente.isPresent()) {
                cliente.setPersona(personaExistente.get());
            } else {
                personaRepository.save(persona);
            }

            // 3. Manejar el Domicilio (Aquí estaba el error)
            if (cliente.getDomicilio() != null) {
                Domicilio domicilio = cliente.getDomicilio();

                Optional<Domicilio> domExistente = domicilioRepository.findByDireccionAndLocalidadAndProvinciaId(
                        domicilio.getDireccion(),
                        domicilio.getLocalidad(),
                        domicilio.getProvincia().getId()
                );

                if (domExistente.isPresent()) {
                    // IMPORTANTE: Si existe, reemplazamos el objeto entero por el de la BD
                    cliente.setDomicilio(domExistente.get());
                } else {
                    // Si no existe, nos aseguramos de que el ID sea null antes de guardar
                    // por si el mapper le puso un 0 o algo que confunda a Hibernate
                    domicilio.setId(null);
                    domicilioRepository.save(domicilio);
                }
            }

            // 4. Ahora que Persona y Domicilio tienen ID, guardamos el Chofer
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
