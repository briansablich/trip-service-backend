package com.tripservice.tripservice.Service.Chofer;

import com.tripservice.tripservice.Dto.ChoferDto;
import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Mapper.ChoferMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class ChoferService implements IChoferService {

    private final ChoferRepository choferRepository;
    private final ChoferMapper choferMapper;

    ChoferService(ChoferRepository choferRepository, ChoferMapper choferMapper) {
        this.choferRepository = choferRepository;
        this.choferMapper = choferMapper;
    }

    @Override
    public Boolean save(ChoferDto choferDto) {
        try{
            choferRepository.save(choferMapper.toEntity(choferDto));
            return true;
        }
        catch(Exception e){
            System.err.println(e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean cambiarEstado(int id) {
        if(choferRepository.existsById(id)){
            ChoferDto choferDto = choferMapper.toDto(choferRepository.findById(id).get());
            choferDto.setEstado(!choferDto.getEstado());
            this.save(choferDto);
            return true;
        } else return false;
    }

    @Override
    public ChoferDto findChoferById(int id) {
        Chofer chofer = choferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el chofer con el id: " + id));
        return choferMapper.toDto(chofer);
    }
}
