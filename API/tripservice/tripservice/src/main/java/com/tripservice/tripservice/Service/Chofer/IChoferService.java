package com.tripservice.tripservice.Service.Chofer;

import com.tripservice.tripservice.Dto.ChoferDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IChoferService {
    Boolean save (ChoferDto choferDto);
    Boolean cambiarEstado (Integer id);
    ChoferDto findChoferById(Integer id);
    Page<ChoferDto> findAllChofers(Pageable page);
}
