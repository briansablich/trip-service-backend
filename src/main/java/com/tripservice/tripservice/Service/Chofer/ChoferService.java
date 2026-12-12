package com.tripservice.tripservice.Service.Chofer;

import com.tripservice.tripservice.Service.Comun.DatosDeFicha;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.ChoferDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Mapper.ChoferMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
class ChoferService implements IChoferService {

    private final VerificadorDeAgencia verificador;

    private final ChoferRepository choferRepository;
    private final ChoferMapper choferMapper;
    private final DatosDeFicha datosDeFicha;

    ChoferService(ChoferRepository choferRepository, ChoferMapper choferMapper, DatosDeFicha datosDeFicha, VerificadorDeAgencia verificador) {
        this.verificador = verificador;
        this.choferRepository = choferRepository;
        this.choferMapper = choferMapper;
        this.datosDeFicha = datosDeFicha;
    }

    @Override
    @Transactional
    public Boolean save(ChoferDto choferDto) {
        verificador.choferAEditar(choferDto.getId());
        if (choferDto.getVehiculo() != null) {
            verificador.vehiculo(choferDto.getVehiculo().getId());
        }
        if (choferDto.getId() != null && choferDto.getPersona() != null) {
            Chofer actual = choferRepository.findById(choferDto.getId()).orElseThrow();
            datosDeFicha.verificarDniParaEdicion(
                    actual.getPersona() == null ? null : actual.getPersona().getId(), choferDto.getPersona().getDni());
        }
        try {
            // 1. Mapear DTO a Entidad
            Chofer chofer = choferMapper.toEntity(choferDto);

            // Persona y domicilio según A3 (ver DatosDeFicha)
            if (chofer.getId() == null) {
                chofer.setPersona(datosDeFicha.personaParaAlta(chofer.getPersona()));
                chofer.setDomicilio(datosDeFicha.domicilioPara(null, chofer.getDomicilio()));
            } else {
                Chofer actual = choferRepository.findById(chofer.getId()).orElseThrow();
                chofer.setPersona(datosDeFicha.personaParaEdicion(
                        actual.getPersona() == null ? null : actual.getPersona().getId(), chofer.getPersona()));
                chofer.setDomicilio(datosDeFicha.domicilioPara(
                        actual.getDomicilio() == null ? null : actual.getDomicilio().getId(), chofer.getDomicilio()));
            }

            // Con persona y domicilio ya guardados, se guarda la ficha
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
}
