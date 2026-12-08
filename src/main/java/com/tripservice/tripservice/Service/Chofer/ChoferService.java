package com.tripservice.tripservice.Service.Chofer;

import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.ChoferDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Domicilio;
import com.tripservice.tripservice.Entity.Persona;
import com.tripservice.tripservice.Mapper.ChoferMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.DomicilioRepository;
import com.tripservice.tripservice.Repository.PersonaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
class ChoferService implements IChoferService {

    private final VerificadorDeAgencia verificador;

    private final ChoferRepository choferRepository;
    private final ChoferMapper choferMapper;
    private final PersonaRepository personaRepository;
    private final DomicilioRepository domicilioRepository;

    ChoferService(ChoferRepository choferRepository, ChoferMapper choferMapper, PersonaRepository personaRepository, DomicilioRepository domicilioRepository, VerificadorDeAgencia verificador) {
        this.verificador = verificador;
        this.choferRepository = choferRepository;
        this.choferMapper = choferMapper;
        this.personaRepository = personaRepository;
        this.domicilioRepository = domicilioRepository;
    }

    @Override
    @Transactional
    public Boolean save(ChoferDto choferDto) {
        verificador.choferAEditar(choferDto.getId());
        if (choferDto.getVehiculo() != null) {
            verificador.vehiculo(choferDto.getVehiculo().getId());
        }
        try {
            // 1. Mapear DTO a Entidad
            Chofer chofer = choferMapper.toEntity(choferDto);

            // 2. Manejar la Persona (Ya lo tenemos)
            Persona persona = chofer.getPersona();
            Optional<Persona> personaExistente = personaRepository.findByDni(persona.getDni());
            if (personaExistente.isPresent()) {
                chofer.setPersona(personaExistente.get());
            } else {
                personaRepository.save(persona);
            }

            // 3. Manejar el Domicilio (Aquí estaba el error)
            if (chofer.getDomicilio() != null) {
                Domicilio domicilio = chofer.getDomicilio();

                Optional<Domicilio> domExistente = domicilioRepository.findByDireccionAndLocalidadAndProvinciaId(
                        domicilio.getDireccion(),
                        domicilio.getLocalidad(),
                        domicilio.getProvincia().getId()
                );

                if (domExistente.isPresent()) {
                    // IMPORTANTE: Si existe, reemplazamos el objeto entero por el de la BD
                    chofer.setDomicilio(domExistente.get());
                } else {
                    // Si no existe, nos aseguramos de que el ID sea null antes de guardar
                    // por si el mapper le puso un 0 o algo que confunda a Hibernate
                    domicilio.setId(null);
                    domicilioRepository.save(domicilio);
                }
            }


            // 4. Ahora que Persona y Domicilio tienen ID, guardamos el Chofer
            choferRepository.save(chofer);
            return true;

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean cambiarEstado(Integer id) {
        if(choferRepository.existsById(id)){
            ChoferDto choferDto = choferMapper.toDto(choferRepository.findById(id).get());
            choferDto.setEstado(!choferDto.getEstado());
            this.save(choferDto);
            return true;
        } else return false;
    }

    @Override
    public ChoferDto findChoferById(Integer id) {
        Chofer chofer = choferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el chofer con el id: " + id));
        return choferMapper.toDto(chofer);
    }

    @Override
    public Page<ChoferDto> findPageChofers(Pageable page) {
        return choferRepository.findAll(page).map(choferMapper::toDto);
    }

    // funcion para hacer filtros
    @Override
    public List<ChoferDto> findAllChofers() {
        return choferRepository.findAll()
                .stream()
                .map(choferMapper::toDto)
                .toList();
    }
}
