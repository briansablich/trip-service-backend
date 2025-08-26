package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
class RendicionService implements  IRendicionService {

    @Override
    public RendicionesxchoferDto findById(Integer id) {
        return null;
    }

    @Override
    public Page<RendicionesxchoferDto> findPage(Pageable pageable) {
        return null;
    }

    @Override
    public Page<RendicionesxchoferDto> findByChoferId(Integer choferId, Pageable pageable) {
        return null;
    }

    @Override
    public List<RendicionesxchoferDto> findAll() {
        return List.of();
    }

    @Override
    public List<RendicionesxchoferDto> getRendicionesxchofer(Integer choferId) {
        return List.of();
    }
}
