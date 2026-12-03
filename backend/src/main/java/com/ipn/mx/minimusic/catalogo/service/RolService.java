package com.ipn.mx.minimusic.catalogo.service;

import com.ipn.mx.minimusic.catalogo.domain.Rol;
import com.ipn.mx.minimusic.catalogo.repository.RolRepository;
import org.springframework.stereotype.Service;

@Service
public class RolService extends CatalogoService<Rol> {

    public RolService(RolRepository repository) {
        super(repository, Rol::new, "Rol");
    }
}
