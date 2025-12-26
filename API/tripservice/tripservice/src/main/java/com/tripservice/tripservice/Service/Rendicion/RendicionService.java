package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Dto.RendicionxviajeDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Mapper.RendicionesxchoferMapper;
import com.tripservice.tripservice.Mapper.RendicionxviajeMapper;
import com.tripservice.tripservice.Repository.RendicionesxchoferRepository;
import com.tripservice.tripservice.Repository.ChoferRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class RendicionService implements  IRendicionService {

    private final RendicionesxchoferRepository rendicionesxchoferRepository;
    private final RendicionesxchoferMapper rendicionesxchoferMapper;
    private final ChoferRepository choferRepository;

    RendicionService(
            RendicionesxchoferRepository rendicionesxchoferRepository
            ,RendicionesxchoferMapper rendicionesxchoferMapper
            ,ChoferRepository choferRepository) {
        this.rendicionesxchoferRepository = rendicionesxchoferRepository;
        this.rendicionesxchoferMapper = rendicionesxchoferMapper;
        this.choferRepository = choferRepository;
    }

    @Override
    public Boolean save(RendicionesxchoferDto rendicionesxchoferDto) {
        try{
            rendicionesxchoferRepository.save(rendicionesxchoferMapper.toEntity(rendicionesxchoferDto));
            return true;
        }
        catch(Exception e){
            System.err.println(e.getMessage());
            return false;
        }
    }

    //rendicionxchofer es la entidad principal (autogenera su id)
    @Override
    public RendicionesxchoferDto findById(Long id) {
        Rendicionesxchofer rendicionesxchofer = rendicionesxchoferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la rendicion con el id: " + id));
        return rendicionesxchoferMapper.toDto(rendicionesxchofer);
    }

    @Override
    public Page<RendicionesxchoferDto> findPage(Pageable pageable) {
        return rendicionesxchoferRepository.findAllByOrderByFechaHoraActualizacionDesc(pageable).map(rendicionesxchoferMapper::toDto);
    }

    @Override
    public Page<RendicionesxchoferDto> findByChoferId(Integer idChofer, Pageable pageable) {
        if (!choferRepository.existsById(idChofer)) {
            throw new ResourceNotFoundException("No existe el chofer con id: " + idChofer);
        }
        // Aquí podrías usar el id directamente si tu repo lo permite,
        // o buscar la entidad si el repo pide el objeto Chofer.
        Chofer chofer = choferRepository.getReferenceById(idChofer);
        return rendicionesxchoferRepository.findByChofer(chofer, pageable).map(rendicionesxchoferMapper::toDto);
    }

    @Override
    public List<RendicionesxchoferDto> findAll() {
        return rendicionesxchoferRepository.findAll()
                .stream()
                .map(rendicionesxchoferMapper::toDto)
                .toList();
    }
}
