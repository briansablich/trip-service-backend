package com.tripservice.tripservice.Service.Cliente;

import com.tripservice.tripservice.Dto.ClienteDto;


public interface IClienteService {
    Boolean save (ClienteDto clienteDto);
    Boolean cambiarEstado (int id);
    ClienteDto findById (int id);
}
