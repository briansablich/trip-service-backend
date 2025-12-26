package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IRendicionService {

    //save
    Boolean save (RendicionesxchoferDto rendicionesxchoferDto);

    //find one
    RendicionesxchoferDto findById(Long id);

    //find page
    Page<RendicionesxchoferDto> findPage(Pageable pageable);
    Page<RendicionesxchoferDto> findByChoferId(Integer idChofer, Pageable pageable);

    //find all
    List<RendicionesxchoferDto> findAll();

}
