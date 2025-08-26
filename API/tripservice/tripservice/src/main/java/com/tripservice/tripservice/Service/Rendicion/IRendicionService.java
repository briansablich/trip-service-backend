package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IRendicionService {

    //find one
    RendicionesxchoferDto findById(Integer id);

    //find page
    Page<RendicionesxchoferDto> findPage(Pageable pageable);
    Page<RendicionesxchoferDto> findByChoferId(Integer choferId, Pageable pageable);

    //find all
    List<RendicionesxchoferDto> findAll();
    List<RendicionesxchoferDto> getRendicionesxchofer(Integer choferId);

}
