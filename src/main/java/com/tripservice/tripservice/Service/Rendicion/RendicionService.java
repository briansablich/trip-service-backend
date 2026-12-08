package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Dto.RendicionxviajeDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import com.tripservice.tripservice.Entity.Rendicionxviaje;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Mapper.RendicionesxchoferMapper;
import com.tripservice.tripservice.Mapper.RendicionxviajeMapper;
import com.tripservice.tripservice.Repository.RendicionesxchoferRepository;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.RendicionxviajeRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class RendicionService implements  IRendicionService {

    private final Permisos permisos;

    private final VerificadorDeAgencia verificador;

    private final RendicionesxchoferRepository rendicionesxchoferRepository;
    private final RendicionesxchoferMapper rendicionesxchoferMapper;
    private final ChoferRepository choferRepository;
    private final ViajeRepository viajeRepository;
    private final RendicionxviajeRepository rendicionxviajeRepository;

    RendicionService(
            RendicionesxchoferRepository rendicionesxchoferRepository
            , RendicionesxchoferMapper rendicionesxchoferMapper
            , ChoferRepository choferRepository, ViajeRepository viajeRepository, RendicionxviajeRepository rendicionxviajeRepository, VerificadorDeAgencia verificador, Permisos permisos) {
        this.permisos = permisos;
        this.verificador = verificador;
        this.rendicionesxchoferRepository = rendicionesxchoferRepository;
        this.rendicionesxchoferMapper = rendicionesxchoferMapper;
        this.choferRepository = choferRepository;
        this.viajeRepository = viajeRepository;
        this.rendicionxviajeRepository = rendicionxviajeRepository;
    }

    @Override
    @Transactional // Si falla un nexo, se borra la rendición principal
    public Boolean save(RendicionesxchoferDto dto) {
        verificador.rendicionAEditar(dto.getId());
        if (dto.getChofer() != null) {
            verificador.chofer(dto.getChofer().getId());
        }
        if (dto.getViajesIds() != null) {
            dto.getViajesIds().forEach(verificador::viaje);
        }
        try {
            // 1. Mapear y guardar la Rendición Principal
            Rendicionesxchofer rendicion = rendicionesxchoferMapper.toEntity(dto);

            // Seteamos el chofer y sistema (puedes usar getReferenceById para no ir a la DB)
            rendicion.setChofer(choferRepository.getReferenceById(dto.getChofer().getId()));

            // Guardamos para obtener el ID de la rendición
            Rendicionesxchofer rendicionGuardada = rendicionesxchoferRepository.save(rendicion);

            // 2. Procesar la tabla nexo (Rendicionxviaje)
            for (Long viajeId : dto.getViajesIds()) {
                // Buscamos el viaje
                Viaje viaje = viajeRepository.findById(viajeId)
                        .orElseThrow(() -> new RuntimeException("Viaje no encontrado: " + viajeId));

                if(viaje.getChofer() != rendicionGuardada.getChofer()){
                    throw new RuntimeException("El viaje " +  viajeId + " es de otro chofer");
                }

                // Creamos la entidad de nexo
                Rendicionxviaje nexo = new Rendicionxviaje();

                // Si usas una clave compuesta (EmbeddedId), asegúrate de setearla
                // nexo.setId(new RendicionxviajeId(rendicion.getId(), viaje.getId()));

                nexo.setViajes(viaje);
                nexo.setIdrendicion(rendicionGuardada);

                // 3. Guardar el nexo
                rendicionxviajeRepository.save(nexo);
            }
            return true;

        } catch (Exception e) {
            System.err.println("Error en rendición: " + e.getMessage());
            throw new RuntimeException("Error al procesar la rendición, se aplica rollback", e);
        }
    }

    //rendicionxchofer es la entidad principal (autogenera su id)
    @Override
    @Transactional
    public RendicionesxchoferDto findById(Long id) {
        // El chofer solo ve sus rendiciones; una de otro chofer, como si no existiera.
        Rendicionesxchofer rendicionesxchofer = rendicionesxchoferRepository.findById(id)
                .filter(r -> permisos.puedeVerDatoDelChofer(r.getChofer().getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la rendicion con el id: " + id));
        return rendicionesxchoferMapper.toDto(rendicionesxchofer);
    }

    @Override
    @Transactional
    public Page<RendicionesxchoferDto> findPage(Pageable pageable) {
        return rendicionesxchoferRepository.findAllByOrderByFechaHoraActualizacionDescIdDesc(pageable).map(rendicionesxchoferMapper::toDto);
    }

    @Override
    @Transactional
    public Page<RendicionesxchoferDto> findByChoferId(Integer idChofer, Pageable pageable) {
        if (!choferRepository.existsById(idChofer)) {
            throw new ResourceNotFoundException("No existe el chofer con id: " + idChofer);
        }
        // Aquí podrías usar el id directamente si tu repo lo permite,
        // o buscar la entidad si el repo pide el objeto Chofer.
        Chofer chofer = choferRepository.getReferenceById(idChofer);
        return rendicionesxchoferRepository.findByChoferOrderByFechaHoraActualizacionDescIdDesc(chofer, pageable).map(rendicionesxchoferMapper::toDto);
    }

    @Override
    @Transactional
    public List<RendicionesxchoferDto> findAll() {
        return rendicionesxchoferRepository.findAllByOrderByFechaHoraActualizacionDescIdDesc()
                .stream()
                .map(rendicionesxchoferMapper::toDto)
                .toList();
    }
}
