package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Dto.ChoferDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Mapper.ChoferMapper;
import com.tripservice.tripservice.Mapper.ViajeMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
class ViajeService implements IViajeService {

    private final ViajeRepository viajeRepository;
    private final ViajeMapper viajeMapper;
    private final ChoferRepository choferRepository;
    private final ChoferMapper choferMapper;

    @Autowired
    ViajeService(ViajeRepository viajeRepository, ViajeMapper viajeMapper, ChoferRepository choferRepository, ChoferMapper choferMapper) {
        this.viajeRepository = viajeRepository;
        this.viajeMapper = viajeMapper;
        this.choferRepository = choferRepository;
        this.choferMapper = choferMapper;
    }

    @Override
    public ViajeDto findById(long id) {
        Viaje viaje = viajeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No existe el viaje con el id: " + id));
        return viajeMapper.toDto(viaje);
    }

    @Override
    public Page<ViajeDto> findByChofer(int idChofer, Pageable pageable) {
        Chofer chofer = choferRepository.findById(idChofer)
                .orElseThrow(() -> new RuntimeException("No existe el chofer"));
        Page<Viaje> viajesPage = viajeRepository.findByChofer(chofer, pageable);
        return viajesPage.map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findPage(Pageable pageable) {
        Page<Viaje> viajesPage = viajeRepository.findAllByOrderByFechahoraviajeDesc(pageable);
        return viajesPage.map(viajeMapper::toDto);
    }

    @Override
    public List<ViajeDto> findAll() {
        return viajeRepository.findAll()
                .stream()
                .map(viajeMapper::toDto)
                .toList();
    }

    @Override
    public boolean save(ViajeDto viajeDto) {
        try {
            viajeRepository.save(viajeMapper.toEntity(viajeDto));
            return true;
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(long id) {
        if(viajeRepository.existsById(id)){
            viajeRepository.deleteById(id);
            return true;
        } else return false;
    }

}
