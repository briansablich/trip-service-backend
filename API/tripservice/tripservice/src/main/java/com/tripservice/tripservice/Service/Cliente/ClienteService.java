package com.tripservice.tripservice.Service.Cliente;

import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Entity.Empresa;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Mapper.ClienteMapper;
import com.tripservice.tripservice.Repository.ClienteRepository;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class ClienteService implements IClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final EmpresaRepository empresaRepository;


    @Autowired
    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper,
                          EmpresaRepository empresaRepository) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.empresaRepository = empresaRepository;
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
