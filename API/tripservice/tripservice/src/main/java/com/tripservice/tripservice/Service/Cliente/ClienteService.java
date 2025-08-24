package com.tripservice.tripservice.Service.Cliente;

import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Dto.DomicilioDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Mapper.ClienteMapper;
import com.tripservice.tripservice.Mapper.DomicilioMapper;
import com.tripservice.tripservice.Repository.ClienteRepository;
import com.tripservice.tripservice.Repository.DomicilioRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class ClienteService implements IClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final DomicilioRepository domicilioRepository;
    private final DomicilioMapper domicilioMapper;

    @Autowired
    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper, DomicilioRepository domicilioRepository,
                          DomicilioMapper domicilioMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.domicilioRepository = domicilioRepository;
        this.domicilioMapper = domicilioMapper;
    }

    //repensar toda esta lógica, debe complejizarse mas
    @Override
    public Boolean save(ClienteDto clienteDto) {
        try{
            clienteRepository.save(clienteMapper.toEntity(clienteDto));
            return true;
        }
        catch(Exception e){
            System.err.println(e.getMessage());
            return false;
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
