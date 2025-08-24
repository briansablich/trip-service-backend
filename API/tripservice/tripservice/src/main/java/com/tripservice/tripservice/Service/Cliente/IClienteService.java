package com.tripservice.tripservice.Service.Cliente;

import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Dto.DomicilioDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import org.springframework.data.domain.Page;

public interface IClienteService {
    Boolean save (ClienteDto clienteDto);
    Boolean cambiarEstado (int id);
    ClienteDto findById (int id);
}
