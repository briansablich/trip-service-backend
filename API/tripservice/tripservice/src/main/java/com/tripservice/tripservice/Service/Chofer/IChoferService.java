package com.tripservice.tripservice.Service.Chofer;

import com.tripservice.tripservice.Dto.ChoferDto;
import com.tripservice.tripservice.Entity.Chofer;

public interface IChoferService {
    Boolean save (ChoferDto choferDto);
    Boolean cambiarEstado (Integer id);
    ChoferDto findChoferById(Integer id);
}
