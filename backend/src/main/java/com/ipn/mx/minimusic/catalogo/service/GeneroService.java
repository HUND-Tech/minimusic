package com.ipn.mx.minimusic.catalogo.service;

import com.ipn.mx.minimusic.catalogo.domain.Genero;
import com.ipn.mx.minimusic.catalogo.repository.GeneroRepository;
import org.springframework.stereotype.Service;

@Service
public class GeneroService extends CatalogoService<Genero> {

    public GeneroService(GeneroRepository repository) {
        super(repository, Genero::new, "Genero");
    }
}
