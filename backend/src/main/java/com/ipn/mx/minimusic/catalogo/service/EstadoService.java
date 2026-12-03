package com.ipn.mx.minimusic.catalogo.service;

import com.ipn.mx.minimusic.catalogo.domain.Estado;
import com.ipn.mx.minimusic.catalogo.repository.EstadoRepository;
import org.springframework.stereotype.Service;

@Service
public class EstadoService extends CatalogoService<Estado> {

    public EstadoService(EstadoRepository repository) {
        super(repository, Estado::new, "Estado");
    }
}
